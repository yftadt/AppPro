package com.library.baseui.utile.app;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

import com.library.baseui.activity.BaseApplication;
import com.library.baseui.activity.BaseCompatActivity;

import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.List;

import sj.mblog.Logx;

//activity 生命周期
public class ActivityCycle {

    private static ActivityCycle instance;

    public static ActivityCycle getInstance() {
        if (instance == null) {
            instance = new ActivityCycle();
        }
        return instance;
    }

    private boolean isRegister;
    private Application application;

    /**
     * 监听程序是否在后台（在Application 调用）
     *
     * @param application
     */
    public void registerCallbacks(Application application) {
        if (isRegister) {
            return;
        }
        isRegister = true;
        this.application = application;
        application.registerActivityLifecycleCallbacks(new ActivityLifecycleListener());
    }


    private int startedCount;//当前可见的Activity数量

    //没有可见Activity即为后台，尚未打开页面时也返回true。
    public boolean isHomeBack() {
        return startedCount == 0;
    }

    //关闭类名与cls 相同的
    public void setFinish(Class cls) {
        String name = cls.getName();
        for (int i = 0; i < acts.size(); i++) {
            SoftReference<Activity> temp = acts.get(i);
            if (temp == null) {
                continue;
            }
            Activity act = temp.get();
            if (act == null) {
                continue;
            }
            String actName = act.getClass().getName();
            if (name.equals(actName)) {
                act.finish();
                return;
            }
        }
    }

    //关闭类名与cls 不相同的
    public void setFinishAllUn(Class cls) {
        String name = cls.getName();
        setFinishAllUn(name);
    }

    public void setFinishAllUn(String name) {
        for (int i = 0; i < acts.size(); i++) {
            SoftReference<Activity> temp = acts.get(i);
            if (temp == null) {
                continue;
            }
            Activity act = temp.get();
            if (act == null) {
                continue;
            }
            if (act.isDestroyed()) {
                continue;
            }
            if (act.isFinishing()) {
                continue;
            }
            String actName = act.getClass().getName();
            if (name.equals(actName)) {
                continue;
            }
            act.finish();
        }
    }

    public boolean isActExist(Class cls) {
        String name = cls.getName();
        boolean isActExist = false;
        for (int i = 0; i < acts.size(); i++) {
            SoftReference<Activity> temp = acts.get(i);
            if (temp == null) {
                continue;
            }
            Activity act = temp.get();
            if (act == null) {
                continue;
            }
            if (act.isDestroyed() || act.isFinishing()) {
                continue;
            }
            String actName = act.getClass().getName();
            if (name.equals(actName)) {
                isActExist = true;
                break;
            }

        }
        return isActExist;
    }


    private List<SoftReference<Activity>> acts = new ArrayList<>();

    //当前的act
    private Activity cursorAct;

    public Activity getCursorAct() {
        return cursorAct;
    }

    class ActivityLifecycleListener implements Application.ActivityLifecycleCallbacks {


        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            onActivityDestroyed(activity);
            acts.add(new SoftReference(activity));
        }

        @Override
        public void onActivityStarted(Activity activity) {
            startedCount++;
        }

        @Override
        public void onActivityResumed(Activity activity) {
            cursorAct = activity;
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
            startedCount--;
            if (isHomeBack() && !activity.isChangingConfigurations()) {
                if (application instanceof BaseApplication) {
                    ((BaseApplication) application).updateXmBadge();
                }
                Logx.d("===>isShow: 回到了后台");
            }
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {

        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            if (cursorAct == activity) {
                cursorAct = null;
            }
            int size = acts.size();
            if (size == 0) {
                return;
            }
            for (int i = (size - 1); i >= 0; i--) {
                SoftReference<Activity> sf = acts.get(i);
                Activity act = sf.get();
                if (act == null) {
                    acts.remove(i);
                    continue;
                }
                if (act == activity) {
                    acts.remove(i);
                    break;
                }

            }
        }
    }
}

