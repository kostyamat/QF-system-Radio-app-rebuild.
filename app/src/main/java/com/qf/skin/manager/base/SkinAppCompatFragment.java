package com.qf.skin.manager.base;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;

/* JADX INFO: loaded from: classes.dex */
public class SkinAppCompatFragment extends Fragment {
    @Override // androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        removeAllView(getView());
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
        if (getActivity() instanceof SkinAppCompatActivity) {
            ((SkinAppCompatActivity) getActivity()).removeSkinView(view);
        }
    }
}

