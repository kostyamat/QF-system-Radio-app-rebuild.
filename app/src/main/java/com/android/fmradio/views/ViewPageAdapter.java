package com.android.fmradio.views;

import android.util.Log;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class ViewPageAdapter extends FragmentPagerAdapter {
    private ArrayList<Fragment> fragmentList;
    FragmentManager mFm;

    public ViewPageAdapter(FragmentManager fragmentManager) {
        super(fragmentManager);
        this.mFm = fragmentManager;
        this.fragmentList = new ArrayList<>();
    }

    @Override // androidx.fragment.app.FragmentPagerAdapter
    public synchronized Fragment getItem(int i) {
        return this.fragmentList.get(i);
    }

    @Override // androidx.viewpager.widget.PagerAdapter
    public synchronized int getCount() {
        return this.fragmentList.size();
    }

    @Override // androidx.viewpager.widget.PagerAdapter
    public CharSequence getPageTitle(int i) {
        Log.d("title", getPageTitle(i).toString());
        return super.getPageTitle(i);
    }

    public synchronized void addFragment(Fragment fragment) {
        this.fragmentList.add(fragment);
        notifyDataSetChanged();
    }

    public synchronized void clearFragment() {
        if (this.fragmentList.size() > 1) {
            this.fragmentList.clear();
        }
        notifyDataSetChanged();
    }

    public synchronized void removeFragment(int i) {
        if (this.fragmentList.size() > i) {
            this.fragmentList.remove(i);
        }
    }
}
