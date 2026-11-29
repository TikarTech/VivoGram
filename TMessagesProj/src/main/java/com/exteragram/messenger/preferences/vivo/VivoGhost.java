/*

 VivoGram ghost mode.
 Approach (filtering outgoing requests, fake replies for "read" requests) follows AyuGram:
 https://github.com/AyuGram/AyuGram4A (c) Radolyn, credited as requested by the authors.
 VivoGram is based on exteraGram: https://github.com/exteraSquad/exteraGram
 Licensed under the GNU GPL v. 3 or later.

*/

package com.exteragram.messenger.preferences.vivo;

import org.telegram.messenger.FileLog;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.RequestDelegateTimestamp;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;
import org.telegram.tgnet.tl.TL_stories;

public final class VivoGhost {

    private VivoGhost() {
    }

    /**
     * Called by ConnectionsManager before a request is sent.
     *
     * @return false if the request must NOT be sent (its completion callback has already been handled here)
     */
    public static boolean beforeSend(TLObject object, RequestDelegate onComplete, RequestDelegateTimestamp onCompleteTimestamp) {
        final VivoConfig cfg = VivoConfig.INSTANCE;

        // typing / upload progress
        if (!cfg.getAyuSendUploadProgress()
                && (object instanceof TLRPC.TL_messages_setTyping || object instanceof TLRPC.TL_messages_setEncryptedTyping)) {
            return false;
        }

        // online status
        if (!cfg.getAyuSendOnlinePackets() && object instanceof TL_account.updateStatus) {
            ((TL_account.updateStatus) object).offline = true;
            return true;
        }

        // "read" receipts
        if (!cfg.getAyuSendReadPackets()) {
            if (object instanceof TL_stories.TL_stories_readStories) {
                return false;
            }
            TLObject fake = null;
            boolean isRead = false;
            if (object instanceof TLRPC.TL_messages_readHistory || object instanceof TLRPC.TL_messages_readMessageContents) {
                TLRPC.TL_messages_affectedMessages res = new TLRPC.TL_messages_affectedMessages();
                res.pts = -1;
                res.pts_count = 0;
                fake = res;
                isRead = true;
            } else if (object instanceof TLRPC.TL_messages_readDiscussion
                    || object instanceof TLRPC.TL_channels_readHistory
                    || object instanceof TLRPC.TL_channels_readMessageContents
                    || object instanceof TLRPC.TL_messages_readEncryptedHistory) {
                fake = new TLRPC.TL_boolTrue();
                isRead = true;
            }
            if (isRead) {
                final TLObject response = fake;
                Utilities.stageQueue.postRunnable(() -> {
                    try {
                        if (onComplete != null) {
                            onComplete.run(response, null);
                        } else if (onCompleteTimestamp != null) {
                            onCompleteTimestamp.run(response, null, 0);
                        }
                    } catch (Throwable t) {
                        FileLog.e(t);
                    }
                });
                return false;
            }
        }
        return true;
    }
}
