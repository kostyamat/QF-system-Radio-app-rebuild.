package com.qf.skin.manager.base;

import android.app.Fragment;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import com.qf.skin.manager.config.SkinConfig;

/* JADX INFO: loaded from: classes.dex */
public class SkinFragment extends Fragment {
    @Override // android.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
    }

    @Override // android.app.Fragment
    public void onDestroyView() {
        if (SkinConfig.useSkinLib) {
            removeAllView(getView());
        }
        super.onDestroyView();
    }

    private void removeAllView(View view) {
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                removeAllView(viewGroup.getChildAt(i));
            }
            removeViewInSkinInflaterFactory(view);
            return;
        }
        removeViewInSkinInflaterFactory(view);
    }

    private void removeViewInSkinInflaterFactory(View view) {
        if (getActivity() instanceof SkinActivity) {
            ((SkinActivity) getActivity()).removeSkinView(view);
        }
    }
}

