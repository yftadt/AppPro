package com.library.baseui.utile.app;

import android.app.Activity;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.icu.util.ULocale;
import android.os.Build;
import android.os.LocaleList;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.library.baseui.activity.BaseApplication;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import sj.mblog.Logx;

public class APKInfo {
    private static APKInfo aPKInfo;
    //版本名称
    private String versionName;
    //版本号
    private int versionCode = -1;
    //手机系统版本,app目标版本
    private int sdkVersion, targetSdkVersion;

    public DisplayMetrics displayMetrics;
    private String appName;
    private String applicationId;
    private String md5, sha1, sha256;

    public static APKInfo getInstance() {
        if (aPKInfo == null) {
            aPKInfo = new APKInfo();
        }
        return aPKInfo;
    }

    public APKInfo() {
        displayMetrics = getContext().getResources().getDisplayMetrics();
        getVersion();
    }

    public Context getContext() {
        return BaseApplication.context;
    }

    public String getAppName() {
        return appName;
    }

    /**
     * Xiaomi（小米）：Xiaomi（小米）、Redmi（红米）、POCO（小米旗下品牌）。
     * HUAWEI（华为）：HUAWEI（华为）、HONOR（部分旧款荣耀）。
     * HONOR（荣耀）：HONOR（荣耀）。
     * OPPO（欧珀）：OPPO（欧珀）；realme（真我）、OnePlus（一加）的制造商值因机型和系统而异。
     * vivo（维沃）：vivo（维沃）、iQOO（爱酷）。
     * samsung（三星）：samsung（三星）。
     * Meizu（魅族）：Meizu（魅族）。
     */
    public String getManufacturer() {
        String name = Build.MANUFACTURER;
        if (name == null) {
            name = "";
        }
        name = name.trim().toLowerCase(Locale.ROOT);
        //小写
        return name;
    }

    //设备品牌，例如 HONOR、Redmi、realme，用于区分同一制造商下的不同品牌。
    public String getBrand() {
        String name = Build.BRAND;
        if (name == null) {
            name = "";
        }
        name = name.trim().toLowerCase(Locale.ROOT);
        //小写
        return name;
    }

    private void getVersion() {
        try {
            PackageManager manager = getContext().getPackageManager();
            String name = getContext().getPackageName();
            PackageInfo info = manager.getPackageInfo(name, 0);
            applicationId = info.packageName;
            //版本名称
            versionName = info.versionName;
            //版本号
            versionCode = info.versionCode;
            int labelRes = info.applicationInfo.labelRes;
            appName = getContext().getResources().getString(labelRes);
        } catch (Exception e) {
            e.printStackTrace();

        }
        //手机系统版本
        sdkVersion = Build.VERSION.SDK_INT;
        try {
            PackageInfo info = getContext().getPackageManager().getPackageInfo(getContext().getPackageName(), 0);
            //app目标版本
            targetSdkVersion = info.applicationInfo.targetSdkVersion;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
    }

    //获取状态栏高度
    public int getStatusBarHeight() {
        int result = 0;
        int resourceId = getContext().getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            result = getContext().getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }

    //===============================================================
    //dip转px
    public float getDIPTOPX(int dip) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dip, displayMetrics);
    }

    /**
     * 已测试：加载图片有效
     *
     * @param resourceId 资源id
     * @return 资源path(比如图片)
     */
    public String getResourcePath(int resourceId) {
        return "android.resource://" + getContext().getApplicationContext().getPackageName() + "/" + resourceId;
    }

    /**
     * @param resourceName 资源名称
     * @return 资源id
     */
    public int getResourceId(String resourceName) {
        ApplicationInfo applicantionInfo = getContext().getApplicationInfo();
        //取得该图片的id  (name 指定图片的名称，"drawable"指定图片存放的目录，appInfo.packageName指定应用程序的包名)
        int resID = getContext().getResources().getIdentifier(resourceName, "drawable", applicantionInfo.packageName);
        if (resID == 0) {
            resID = getContext().getResources().getIdentifier(resourceName, "mipmap", applicantionInfo.packageName);
        }
        return resID;
    }

    /**
     * @param name Assts下的资源名称（包括后缀名）
     * @return 资源Path
     */
    public static String getAsstsPath(String name) {
        String path = "file:///android_asset/" + name;
        return path;
    }

    //获取屏幕宽度
    public float getScreenWidthPixels() {
        return displayMetrics.widthPixels;
    }

    //获取屏幕高度
    public float getScreenHeightPixels() {
        return displayMetrics.heightPixels;
    }

    //屏幕单位
    public float getDensity() {
        return displayMetrics.density;
    }

    public String getVersionName() {
        return versionName;
    }

    public int getVersionCode() {
        return versionCode;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public int getSdkVersion() {
        return sdkVersion;
    }

    public int getTargetSdkVersion() {
        return targetSdkVersion;
    }

    //
    //Application 下的meta-data 值
    public String getMetaDataApplication(String key) {
        String value = "";
        try {
            ApplicationInfo appInfo = getContext().getPackageManager().getApplicationInfo(BaseApplication.context.getPackageName(), PackageManager.GET_META_DATA);
            value = appInfo.metaData.getString(key);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return value;
    }

    //Activity 下的meta-data 值
    public String getMetaDataActivity(Activity activity, String key) {
        String value = "";
        try {
            ActivityInfo info = getContext().getPackageManager().getActivityInfo(activity.getComponentName(), PackageManager.GET_META_DATA);
            value = info.metaData.getString(key);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return value;
    }

    //Service 下的meta-data 值
    public String getMetaDataService(Class<?> serviceClass, String key) {
        String value = "";
        try {
            ComponentName cn = new ComponentName(BaseApplication.context, serviceClass);
            ServiceInfo info = BaseApplication.context.getPackageManager().getServiceInfo(cn, PackageManager.GET_META_DATA);
            value = info.metaData.getString(key);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return value;
    }

    //获取receiver 下的meta-data 值
    public String getMetaDataReceiver(Class<?> receiverClass, String key) {
        String value = "";
        try {
            ComponentName cn = new ComponentName(BaseApplication.context, receiverClass);
            ActivityInfo info = BaseApplication.context.getPackageManager().getReceiverInfo(cn, PackageManager.GET_META_DATA);
            value = info.metaData.getString(key);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return value;
    }

    public String getAndrodiId() {
        ContentResolver contentResolver = getContext().getContentResolver();
        String androidId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID);
        return androidId;
    }

    private APKSignature apkSignature;

    private APKSignature getAPKSignature() {
        Context context = getContext();
        PackageManager manager = context.getPackageManager();
        String packName = context.getPackageName();
        try {
            PackageInfo info = manager.getPackageInfo(packName, PackageManager.GET_SIGNATURES);
            apkSignature = new APKSignature(info.signatures);

        } catch (PackageManager.NameNotFoundException e) {
        }
        return apkSignature;

    }


    public String getAppSignatureSHA1() {
        if (!TextUtils.isEmpty(sha1)) {
            return sha1;
        }
        APKSignature temp = getAPKSignature();
        if (temp != null) {
            sha1 = temp.getSHA1();

        }
        return sha1;
    }

    public String getAppSignatureSHA256() {
        if (!TextUtils.isEmpty(sha256)) {
            return sha256;
        }
        APKSignature temp = getAPKSignature();
        if (temp != null) {
            sha256 = temp.getSHA256();

        }
        return sha256;
    }

    public String getAppSignatureMD5() {
        if (!TextUtils.isEmpty(md5)) {
            return md5;
        }
        APKSignature temp = getAPKSignature();
        if (temp != null) {
            md5 = temp.getMD5();
        }
        return md5;
    }

    private String tag = "APKInfo_";

    public void log() {
        Locale locale = Locale.getDefault(); // 获取当前Locale，通常对应于设备语言设置和区域设置
        Locale newLocale = new Locale("", "");
        Logx.d(tag, "语言：" + locale.toLanguageTag() + "-" + newLocale.getDisplayName() + "  " + newLocale.toLanguageTag() + "-" + newLocale.getDisplayName());
        TimeZone timeZone = TimeZone.getTimeZone(locale.toLanguageTag()); // 使用Locale获取TimeZone
        String timeZoneID = timeZone.getID();
        String displayName = timeZone.getDisplayName();
        Logx.d(tag, "Locale时区（当前时区）: " + timeZoneID + " -Display Name: " + displayName);
        //
        setTimeZoneData("Asia/Shanghai");
        //
        Calendar calendar = Calendar.getInstance();
        timeZone = calendar.getTimeZone();
        timeZoneID = timeZone.getID();
        displayName = timeZone.getDisplayName();
        Logx.d(tag, "日历时区（当前时区）: " + timeZoneID + " -Display Name: " + displayName);
        //
        timeZone = TimeZone.getDefault();
        timeZoneID = timeZone.getID();
        displayName = timeZone.getDisplayName();
        Logx.d(tag, "默认时区（当前时区）: " + timeZoneID + " -Display Name: " + displayName);
        setTimeZoneAll();
    }

    private void setTimeZoneData(String timeZoneID) {
        TimeZone timeZone = TimeZone.getTimeZone(timeZoneID);
        timeZoneID = timeZone.getID();
        String displayName = timeZone.getDisplayName();
        String time = "--";
        // time = DateUtile.getTimeZone(timeZoneID);
        Logx.d(tag, "Time Zone ID: " + timeZoneID + " -Display Name: " + displayName + " 当前时间：" + time);
    }

    private String timeZoneID;

    //获取时区id
    public String getTimeZoneId() {
        if (!TextUtils.isEmpty(timeZoneID)) {
            return timeZoneID;
        }
        TimeZone timeZone = TimeZone.getDefault();
        timeZoneID = timeZone.getID();
        //displayName = timeZone.getDisplayName();
        return timeZoneID;
    }

    //重置时区
    public void restTimeZone() {
        timeZoneID = "";
    }

    //所有时区
    public void setTimeZoneAll() {
        Logx.d(tag, "获取所有时区");
        // 获取所有时区ID
        String[] zoneIds = TimeZone.getAvailableIDs();
        // 打印所有时区ID
        for (String id : zoneIds) {
            setTimeZoneData(id);
        }
    }


    //获取当前使用的语言
    public String getAppLanguage() {
        LocaleList locales = getContext().getResources().getConfiguration().getLocales();
        //语言信息
        Locale locale = locales.get(0);
        // 转换
        ULocale uLocale = ULocale.forLocale(locale);
        //补齐文字体系 这里用它补齐语言信息。根据已有信息推断、补齐，例如把 zh-TW 补齐成 zh-Hant-TW，明确它是繁体中文，方便匹配语言选项
        uLocale = ULocale.addLikelySubtags(uLocale);
        // 转换
        Locale allLocale = uLocale.toLocale();
        return allLocale.getLanguage();
    }

    //读取App 当前使用语言
    public String getLanguageNameRead(int namesReadId, int tagsSysId) {
        String[] names = getContext().getResources().getStringArray(namesReadId);
        String[] tags = getContext().getResources().getStringArray(tagsSysId);
        int optIndex = getLanguages(names, tags);
        return names[optIndex];
    }

    //读取App 当前使用语言
    public String getLanguageNameSys(int namesReadId, int tagsSysId) {
        String[] names = getContext().getResources().getStringArray(namesReadId);
        String[] tags = getContext().getResources().getStringArray(tagsSysId);
        int optIndex = getLanguages(names, tags);
        return tags[optIndex];
    }

    /**
     * 获取当前 App 语言对应的显示名称，不会切换语言。
     *
     * @param namesReadId 外部传入的语言名称数组，与 tags 的顺序一一对应。
     * @param tagsSysId   外部传入的语言标识数组，例如 en、ja、zh-Hant。
     * @return names[index]
     */
    public int getLanguages(String[] namesReadId, String[] tagsSysId) {
        int optIndex = 0;
        if (namesReadId == null || tagsSysId == null || namesReadId.length == 0 || namesReadId.length != tagsSysId.length) {
            return 0;
        }
        LocaleList locales = getContext().getResources().getConfiguration().getLocales();
        //语言信息
        Locale locale = locales.get(0);
        // 转换
        ULocale uLocale = ULocale.forLocale(locale);
        //补齐文字体系 这里用它补齐语言信息。根据已有信息推断、补齐，例如把 zh-TW 补齐成 zh-Hant-TW，明确它是繁体中文，方便匹配语言选项
        uLocale = ULocale.addLikelySubtags(uLocale);
        // 转换  当前语言
        Locale nowLocale = uLocale.toLocale();
        //
        for (int index = 0; index < tagsSysId.length; index++) {
            //比如 tags[index] = "zh-Hant" ULocale  就表示繁体中文，供后面补齐信息、与当前语言比较
            ULocale tagUlocale = ULocale.forLanguageTag(tagsSysId[index]);
            //补齐语言
            Locale tagLocale = ULocale.addLikelySubtags(tagUlocale).toLocale();
            boolean isMatchingLanguage = LocaleListCompat.matchesLanguageAndScript(tagLocale, nowLocale);
            if (isMatchingLanguage) {
                optIndex = index;
                break;
            }
        }
        // 未匹配到时，返回外部传入的第一种语言名称。
        return optIndex;
    }

    //设置App当前语言
    public void setLanguageSys(int namesReadId, int tagsSysId, String optLanguageSys) {
        if (TextUtils.isEmpty(optLanguageSys)) {
            return;
        }
        String[] names = getContext().getResources().getStringArray(namesReadId);
        String[] tags = getContext().getResources().getStringArray(tagsSysId);
        ArrayList<String> sys = new ArrayList<>(Arrays.asList(tags));
        int index = sys.indexOf(optLanguageSys);
        if (index == -1) {
            return;
        }
        int optIndex = getLanguages(names, tags);
        String nowSys = tags[optIndex];
        if (nowSys.equals(optLanguageSys)) {
            return;
        }
        setLanguageSys(optLanguageSys);
    }

    public void setLanguageSys(String optLanguageSys) {
        if (TextUtils.isEmpty(optLanguageSys)) {
            return;
        }
        AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(optLanguageSys)
        );
    }

    //================获取厂商系统===============================
    public Map<String, String> sysUis = new HashMap<>();

    public String getSYSManufacturerUI(String key, String def) {
        String vaue = sysUis.get(key);
        if (vaue != null) {
            return vaue;
        }
        String value = def;
        try {
            Class<?> c = Class.forName("android.os.SystemProperties");
            java.lang.reflect.Method m = c.getMethod("get", String.class, String.class);
            value = (String) m.invoke(null, key, def);

        } catch (Throwable ignored) {
            // 反射失败，走兜底
            value = getPropByShell(key, def);   // 你上面那段
        }
        if (value == null) {
            value = "";
        }
        sysUis.put(key, value);
        return value;
    }

    private static String getPropByShell(String key, String def) {
        Process process = null;
        try {
            process = Runtime.getRuntime().exec(new String[]{"getprop", key});
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String value = reader.readLine();
                if (value == null) {
                    value = def;
                }
                return value.trim();
            }
        } catch (IOException e) {
            return def;
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }
}

