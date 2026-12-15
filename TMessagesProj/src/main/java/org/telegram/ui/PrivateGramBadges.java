package org.telegram.ui;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.R;

public final class PrivateGramBadges {

    public static final long DOC_MAJOR = 6279483680040919069L;
    public static final long DOC_DEVELOPER = 9100000000000001L;
    public static final long DOC_CREATOR = 9100000000000002L;

    private PrivateGramBadges() {}

    public static boolean isCustomBadge(long docId) {
        return docId == DOC_MAJOR || docId == DOC_DEVELOPER || docId == DOC_CREATOR;
    }

    public static int drawableResForDocId(long docId) {
        if (docId == DOC_MAJOR) return R.drawable.pg_badge_major;
        if (docId == DOC_DEVELOPER) return R.drawable.pg_badge_developer;
        if (docId == DOC_CREATOR) return R.drawable.pg_badge_creator;
        return 0;
    }

    public static Drawable getBadgeDrawable(long docId) {
        int res = drawableResForDocId(docId);
        if (res == 0) return null;
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) return null;
        Drawable d = ContextCompat.getDrawable(ctx, res);
        return d != null ? d.mutate() : null;
    }
}
