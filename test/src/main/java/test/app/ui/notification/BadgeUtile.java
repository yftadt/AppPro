package test.app.ui.notification;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.ContentProviderClient;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;


import com.library.baseui.activity.BaseApplication;
import com.library.baseui.utile.app.APKInfo;
import com.library.baseui.utile.app.ActivityCycle;
import com.library.baseui.utile.file.DataSave;
import com.library.baseui.utile.other.NumberUtile;

import java.lang.reflect.Field;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import sj.mblog.Logx;


/**
 * 支持：本应用至少8.0
 *
 *
 * <p>
 * 一：华为,设备制造商标识为 HUAWEI
 * 1.0： huawei（华为），honor(旧荣耀)
 * 1.1： 文档网址：https://developer.huawei.com/consumer/cn/doc/Corner-Guides/30802
 * 1.2： 系统：EMUI 4.1 及以上、桌面版本 6.3.29；部分旧荣耀使用 Magic UI，以实际系统及华为桌面接口为准。
 * 1.3： 权限：声明 <uses-permission android:name="com.huawei.android.launcher.permission.CHANGE_BADGE" />
 * 1.4：对于 notification.number 的支持：本开发指导书未明确说明是否支持及起始版本。
 * 1.5：使用：通过本地 change_badge 接口设置数字角标，无需传入 Notification 或通过推送下发。
 * -----URI：content://com.huawei.android.launcher.settings/badge/。
 * -----传入 package（应用包名）、class（桌面启动 Activity 完整类名）、badgenumber（角标数量）。
 * -----数量为 0 时隐藏，大于 0 时显示；打开或退出应用后是否显示仍由该数量决定。
 *
 *
 * <p>
 * 二：荣耀,设备制造商标识为 HONOR
 * 1.0：honor（荣耀）
 * 1.1：文档网址：https://contentplatform-drcn.hihonorcdn.com/developerPlatform/%E8%8D%A3%E8%80%80%E6%A1%8C%E9%9D%A2%E8%A7%92%E6%A0%87%E5%BC%80%E5%8F%91%E6%8C%87%E5%AF%BC%E4%B9%A6.pdf
 * 1.2：系统 UI：Magic UI / MagicOS。
 * 1.3：权限：文档未要求专用角标权限。
 * -----兼容华为旧接口时，权限：声明 <uses-permission android:name="com.huawei.android.launcher.permission.CHANGE_BADGE" />
 * 1.4：对于 notification.number 的支持：指导书未明确说明是否支持及起始版本；第 2.5 节仅说明 Android 8.0（O）起支持圆点角标，通过 NotificationChannel.setShowBadge 控制。
 * 1.5：使用：本地接口不依赖 Notification 或荣耀推送，先用 getType 检测荣耀 URI，不可用时检测华为旧 URI，均不可用则不调用。
 * -----荣耀 URI：content://com.hihonor.android.launcher.settings/badge/；
 * -----调用 change_badge，传入 package（应用包名）、class（桌面启动 Activity 完整类名）、badgenumber（角标数量）。
 * -----数量为 0 时隐藏，大于 0 时显示；打开或退出应用后是否显示仍由该数量决定，文档未规定小于 100。
 *
 *
 * <p>
 * 三：小米,设备制造商标识通常为 Xiaomi
 * 1.0 xiaomi(小米)
 * 1.1 文档网址： https://dev.mi.com/xiaomihyperos/documentation/detail?pId=1510
 * 1.2：系统 UI：MIUI / HyperOS；本文档按 MIUI 版本说明角标适配，未单独明确 HyperOS 的支持版本。
 * -----系统演进顺序为 MIUI 12 → MIUI 13 → MIUI 14 → HyperOS，HyperOS 是 MIUI 的后继系统。
 * -----HyperOS 版本号从 1 开始，不能直接与 MIUI 12 比较；当前代码分别通过 ro.miui.ui.version.name 和 ro.mi.os.version.name 属性识别 MIUI 与 HyperOS。
 * 1.3：权限：文档未要求厂商专用角标权限。
 * 1.4：对于 notification.number 的支持：
 * -----第 2.2 节说明，由于 Google 屏蔽了 hideAPI 的反射调用，因此 MIUI 12 及以后可使用 notification.number
 * -----或 Notification.Builder.setNumber。
 * 1.5：使用：MIUI 6～11 反射调用 Notification.extraNotification 的 setMessageCount(int)；
 * -----MIUI 12 及以后设置 notification.number；当前实现中 HyperOS 全部版本也设置 notification.number。
 * -----需要传入 Notification，设置后由原通知流程发布或更新通知；进度条样式和常驻通知不显示角标。
 * -----默认角标数字为通知条数；MIUI 低于 6 返回 false；两个系统属性都为空时，按原生系统处理，调用 androidSys 设置 notification.number。
 * -----Notification 为空时返回 false；设置 notification.number 后返回 true 仅表示参数已设置，不保证桌面显示指定数字。
 * 2.0 redmi（红米）
 * 2.1 文档网址：无（ 同上）
 * 2.2 系统：MIUI / HyperOS（ 澎湃 OS）
 * 2.3 权限：无（ 同上）
 * 2.4 对于 notification.number 的支持：无（ 同上）
 * 2.5 使用：无（ 同上）
 * 3.0 POCO(小米旗下  受众在国外)
 * 3.1 文档网址：同小米
 * 3.2 系统：MIUI / HyperOS（ 澎湃 OS）
 * 3.3 权限：无（ 同上）
 * 3.4 对于 notification.number 的支持：无（ 同上）
 * 3.5 使用：无（ 同上）
 *
 *
 * <p>
 * 四：OPPO,设备制造商标识为 OPPO，兼容相关品牌
 * 1.0 oppo（OPPO）
 * 1.1 文档网址：https://open.oppomobile.com/documentation/page/info?id=13843
 * -----接入开发指引：https://open.oppomobile.com/documentation/page/info?id=13844
 * 1.2 系统：ColorOS；ColorOS 16.0 及以上支持开发者自主接入数字角标，旧版方案受邀请或申请资格限制。
 * 1.3 权限：ColorOS 16 及以上声明 <uses-permission android:name="com.oplus.notification.permission.BADGE_DIGITAL" />；旧版方案声明 <uses-permission android:name="com.oppo.launcher.permission.WRITE_SETTINGS" />
 * -----应用角标默认未授权，需用户主动开启；符合条件的办公类应用可申请默认开启。
 * 1.4 对于 notification.number 的支持：上述官方文档未明确说明是否支持及起始版本，不能认定仅设置该字段即可更新数字角标。
 * 1.5 使用：ColorOS 版本属性非空时调用 oppoColorOS，仅 16 及以上调用本地角标接口；版本解析失败或低于 16 返回 false。
 * -----两个 ColorOS 版本属性都为空时，按原生系统处理，调用 androidSys 设置 notification.number；Notification 为空返回 false，非空设置后返回 true，仅表示参数已设置。
 * -----需完成 OPPO PUSH 接入及角标 API 对接，并满足用户角标开关、消息类型等要求；本地方法无需传入 Notification。
 * -----URI：content://com.android.badge/badge；调用 setAppBadgeCount，Bundle 中 app_badge_count 为目标数量，返回 Bundle 非空表示调用生效。
 * -----调用时输出包含 set oplus badge count 及目标数量的系统日志。
 * -----仅允许通讯、服务等用户强相关消息；资讯推荐、内容营销、点赞、评论、关注等不允许设置角标；数字应与应用首页相应数字标识之和一致。
 * 2.0  realme（真我  受众在国外  系统都是 原生 8.0以上）
 * 2.1 文档网址： 无（ 同上）
 * 2.2 系统：realme UI，早期部分机型使用 ColorOS；realme UI 版本号不能直接等同于 ColorOS 版本号。
 * 2.3 权限： 无（ 同上）
 * 2.4 对于 notification.number 的支持：无（ 同上）
 * 2.5 使用：无（ 同上）
 * 3.0 oneplus（一加）
 * 3.1 文档网址：参考上述 OPPO 角标使用规范及接入开发指引；未查到独立的一加角标开发文档。
 * -----官方开发者入口：https://open.oppomobile.com/，一加国内官网底部的“开放平台”指向该地址。
 * 3.2 系统：国内机型主要使用 ColorOS，海外机型主要使用 OxygenOS（氧 OS），早期国内机型使用 HydrogenOS（氢 OS）。
 * 3.3 权限：采用 OPPO ColorOS 角标方案时参考 1.3；OxygenOS、HydrogenOS 的专用角标权限未确认。
 * 3.4 对于 notification.number 的支持：上述官方文档未单独明确一加是否支持及起始版本。
 * 3.5 使用：搭载 ColorOS 的设备参考上述 OPPO 方案及接入条件；OxygenOS、HydrogenOS 的适用范围未在上述文档中明确列出，版本号不能直接作为 ColorOS 版本号使用。
 * -----当前 setOppo 中 oneplus 分支读取 oplusrom 属性，非空时调用 oppoColorOS；其余分支调用 androidSys 设置通知数量。
 *
 *
 * <p>
 * 五：魅族,设备制造商标识为 Meizu
 * 1.0：meizu（魅族）。
 * 1.1：文档网址：https://open.flyme.cn/docs?id=207
 * 1.2：系统 UI：Flyme，魅族手机均使用 Flyme
 * 1.3：权限：声明 <uses-permission android:name="com.meizu.flyme.launcher.permission.WRITE_BADGE_EXTRAS" />
 * 1.4：对于 notification.number 的支持：官方文档未明确说明是否支持及起始版本。
 * 1.5：使用：调用本地 change_badge 接口，无需传入 Notification 或通过推送下发。
 * -----URI：content://com.meizu.flyme.launcher.app_extras/badge_extras。
 * -----传入 package（应用包名）、class（桌面启动 Activity 完整类名）、badge_number（目标数量）。
 * -----用户需开启应用通知及“数字通知”角标，数字应与端内未读消息一致；打开应用或清理通知不会自动清除角标，需主动清理。
 *
 *
 * <p>
 * 六：vivo,设备制造商标识为 vivo
 * 1.0 vivo（维沃）
 * 1.1 文档网址：
 * -------------介绍：https://dev.vivo.com.cn/documentCenter/doc/459
 * -------------接入：https://dev.vivo.com.cn/documentCenter/doc/787
 * 1.2 系统：
 * --------2013–2020  国内：Funtouch OS 海外：Funtouch OS(也叫vos)
 * --------2020 至今  国内：OriginOS    海外：Funtouch OS(也叫vos)(沿用旧名)
 * 1.3 权限：
 * --------Funtouch OS  声明 <uses-permission android:name="com.vivo.notification.permission.BADGE_ICON" />
 * --------OriginOS     声明 <uses-permission android:name="com.vivo.abe.permission.launcher.notification.num" />
 * 1.4 对于 notification.number 的支持：官方文档未明确说明是否支持及起始版本。
 * 1.5 使用：
 * -------内销：currentOsName:Funtouch、currentOsVersion:12.0 以上支持新接口(OriginOS)
 * -------外销：currentOsName: vos、currentOsVersion:2.0 以上支持新接口(OriginOS)
 * 2.0 iqoo（iQOO，vivo 旗下）
 * 2.1 文档网址：无(同 vivo)
 * 2.2 系统：OriginOS（国内）/ Funtouch OS（海外） (同 vivo)
 * 2.3 权限：无(同 vivo)
 * 2.4 对于 notification.number 的支持：无(同 vivo)
 * 2.5 使用：无(同 vivo)
 *
 *
 * <p>
 * 七：三星,设备制造商标识为 samsung
 * 1.0：samsung（三星）。
 * 1.1：文档网址：无
 * -----Android 中文文档：https://developer.android.google.cn/develop/ui/views/notifications/badges?hl=zh-cn
 * 1.2：系统 UI：
 * -----Bada   完全自研2010–2013 手机（Wave 系列）已停
 * -----Tizen  自研（Linux 内核）手表、电视、家电为主；手机短暂用于 Z 系列（2015–2017）手机已弃，其他品类仍在用
 * -----One UI 基于 Android 定制现在所有三星手机主流
 * 1.3：权限：无
 * 1.4：对于 notification.number 的支持： 目前测试有效
 * 1.5：使用：使用  notification.number
 *
 */
public final class BadgeUtile {

    /**
     * 设置桌面角标；数量大于 0 时，设置厂商角标成功后，通过 InformManager 发布或更新 ID 为 99 的静默通知。
     * 数量为 0 时，调用厂商本地接口清零，并删除 ID 为 99 的通知，不创建新通知；负数不处理。
     * 角标表现取决于系统桌面及用户设置。
     */
    public static void setBadgeNum(Context context, int badgeNum) {
        if (badgeNum < 0) {
            return;
        }
        APKInfo apkInfo = APKInfo.getInstance();
        String manufacturer = apkInfo.getManufacturer();
        if (manufacturer == null) {
            return;
        }

        if (badgeNum == 0) {
            setDel(manufacturer, context);
        } else {
            setUpdate(manufacturer, context, badgeNum);
        }
    }

    //只更新小米
    public static void setUpdateToXM() {
        if (badgeNumNow <= 0) {
            return;
        }
        APKInfo apkInfo = APKInfo.getInstance();
        String manufacturer = apkInfo.getManufacturer();
        //"xiaomi"  一定要在后台 发送通知才有用
        //if ("xiaomi".equals(manufacturer)) {
        setUpdate(manufacturer, BaseApplication.context, badgeNumNow);
        // }
    }

    //小米专用
    private static int xiaomiId = -1;
    private static String badge_tag = "Badge";
    //记录角标数
    private static int badgeNumNow;

    private static void setUpdate(String manufacturer, Context context, int badgeNum) {
        badgeNumNow = badgeNum;
        boolean isHomeBack = ActivityCycle.getInstance().isHomeBack();
        if (!isHomeBack) {
            return;
        }
        InformManager manager = InformManager.getInstance(context);
        Notification notification = getNotification(manager, context, badgeNum);
        boolean isShow = setBadgeManufacturer(manufacturer, context, notification, badgeNum);
        switch (manufacturer) {
            case "xiaomi":
                if (isShow) {
                    if (xiaomiId == -1) {
                        String str = DataSave.stringGet(DataSave.notice_badge);
                        xiaomiId = NumberUtile.getStringToInt(str, -2);
                        if (xiaomiId < 0) {
                            xiaomiId = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
                        }
                    }
                    if (xiaomiId > 0) {
                        manager.clearNotifyId(badge_tag, xiaomiId);
                    }
                    xiaomiId += 1;
                    // xiaomiId = 99;
                    notification.when = System.currentTimeMillis();
                    manager.showNow(badge_tag, xiaomiId, notification);
                    DataSave.stringSave(DataSave.notice_badge, xiaomiId);
                }
                break;
            default:
                if (isShow) {
                    notification.when = System.currentTimeMillis();
                    manager.showNow(badge_tag, 99, notification);
                }
                break;
        }

    }

    private static void setDel(String manufacturer, Context context) {
        badgeNumNow = 0;
        InformManager manager = InformManager.getInstance(context);
        switch (manufacturer) {
            case "xiaomi":
                if (xiaomiId == -1) {
                    String str = DataSave.stringGet(DataSave.notice_badge);
                    xiaomiId = NumberUtile.getStringToInt(str, -2);
                }
                if (xiaomiId > 0) {
                    manager.clearNotifyId(badge_tag, xiaomiId);
                }
                break;
            default:
                //清零厂商接口设置的桌面角标。
                setBadgeManufacturer(manufacturer, context, null, 0);
                manager.clearNotifyId(badge_tag, 99);
                break;
        }

    }

    private static Notification getNotification(InformManager manage, Context context, int badgeNum) {
        InformBean informBean = new InformBean();
        informBean.informId = 99;
        informBean.informReqCode = 99;
        informBean.informAutoCancel = true;
        informBean.msgTitle = "你有未读消息"+badgeNum+"条";
        informBean.msgContent = "未读消息：新消息/任务未领取奖励";
        informBean.badgeCount = badgeNum;

        NotificationCompat.Builder builder = manage.setInformContent(informBean)
                .setSilent(true)
                .setOnlyAlertOnce(true);
        Intent dismissIntent = new Intent(context, BadgeNotificationDismissReceiver.class);
        //点击通知发送显式广播给 BadgeNotificationDismissReceiver，不跳转页面；informAutoCancel=true 使通知点击后自动消失。
        //接收器需在 AndroidManifest.xml 的 application 内注册，无需 intent-filter：
        //<receiver android:name="com.app.notification.BadgeNotificationDismissReceiver" android:exported="false" />
        builder.setContentIntent(PendingIntent.getBroadcast(context, informBean.informReqCode,
                dismissIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        Notification notification = builder.build();
        return notification;

    }


    /**
     * 按厂商设置角标
     */
    private static boolean setBadgeManufacturer(String manufacturer, Context context, @Nullable Notification notification,
                                                int badgeNum) {
        boolean isOk = false;
        //先按制造商分发，再由各厂商方法判断旗下品牌。
        switch (manufacturer) {
            case "huawei": //华为
                isOk = setHuawei(context, badgeNum);
                break;
            case "honor": //荣耀
                isOk = setHonor(context, badgeNum);
                break;
            case "xiaomi": //小米
                isOk = setXiaomi(notification, badgeNum);
                break;
            case "oppo": //欧珀
                isOk = setOppo(context, notification, badgeNum);
                break;
            case "vivo": //维沃
                isOk = setVivo(context, badgeNum);
                break;
            case "meizu": //魅族
                isOk = setMeizu(context, badgeNum);
                break;
            case "samsung": //三星
                isOk = setSamsung(context, notification, badgeNum);
                break;
            default:
                isOk = setBadgeBrand(context, notification, badgeNum);
                break;
        }

        return isOk;
    }

    //按品牌设置角标
    private static boolean setBadgeBrand(Context context, @Nullable Notification notification,
                                         int badgeNum) {
        boolean isOk = false;
        String brand = APKInfo.getInstance().getBrand();
        switch (brand) {
            case "huawei": //华为
                isOk = setHuawei(context, badgeNum);
                break;
            case "honor": //荣耀
                isOk = setHonor(context, badgeNum);
                break;
            case "xiaomi": //小米
            case "redmi": //红米
            case "poco": //小米旗下 POCO 品牌
                isOk = setXiaomi(notification, badgeNum);
                break;
            case "oppo": //欧珀
            case "realme": //真我
            case "oneplus": //一加
                isOk = setOppo(context, notification, badgeNum);
                break;
            case "vivo": //维沃
            case "iqoo": //爱酷
                isOk = setVivo(context, badgeNum);
                break;
            case "meizu": //魅族
                isOk = setMeizu(context, badgeNum);
                break;
            case "samsung": //三星
                isOk = setSamsung(context, notification, badgeNum);
                break;
            default:
                isOk = androidSys(notification, badgeNum);
                break;
        }
        return isOk;
    }

    //通过系统登记的启动组件获取桌面 Activity，兼容后续调整启动页或使用 activity-alias。
    private static ComponentName getLauncher(Context context) {
        try {
            ComponentName componentName = null;
            Intent intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            if (intent != null) {
                componentName = intent.getComponent();
            }
            return componentName;
        } catch (Exception e) {
            Logx.d("BadgeUtile", "获取桌面启动组件失败：" + e.getMessage());
            return null;
        }
    }


    private static boolean setHuawei(Context context, int badgeNum) {
        boolean isOk = false;
        APKInfo apkInfo = APKInfo.getInstance();
        String brand = apkInfo.getBrand();
        switch (brand) {
            case "huawei":
                //华为
                //文档 https://developer.huawei.com/consumer/cn/doc/Corner-Guides/30802
                //权限：声明 <uses-permission android:name="com.huawei.android.launcher.permission.CHANGE_BADGE" />
                //huawei 华为
                //系统版本：EMUI4.1 及以上
                //桌面版本：6.3.29
            case "honor":
                //制造商为华为的旧款荣耀，共用华为桌面接口。
                ComponentName launcher = getLauncher(context);
                if (launcher == null) {
                    return false;
                }
                Bundle extras = new Bundle();
                extras.putString("package", context.getPackageName());
                extras.putString("class", launcher.getClassName());
                extras.putInt("badgenumber", badgeNum);
                Uri uri = Uri.parse("content://com.huawei.android.launcher.settings/badge/");
                isOk = call(context, uri, "change_badge", null, extras);
                break;
        }

        return isOk;
    }


    private static boolean setHonor(Context context, int badgeNum) {
        boolean isOk = false;
        String brand = APKInfo.getInstance().getBrand();
        switch (brand) {
            case "honor":
                //荣耀
                ComponentName launcher = getLauncher(context);
                if (launcher == null) {
                    return false;
                }
                Uri uri = Uri.parse("content://com.hihonor.android.launcher.settings/badge/");
                try {
                    if (TextUtils.isEmpty(context.getContentResolver().getType(uri))) {
                        uri = Uri.parse("content://com.huawei.android.launcher.settings/badge/");
                        if (TextUtils.isEmpty(context.getContentResolver().getType(uri))) {
                            return false;
                        }
                    }
                } catch (Exception e) {
                    Logx.d("BadgeUtile", "荣耀角标接口类型查询失败：" + e.getMessage());
                    return false;
                }
                Bundle extras = new Bundle();
                extras.putString("package", context.getPackageName());
                extras.putString("class", launcher.getClassName());
                extras.putInt("badgenumber", badgeNum);
                isOk = call(context, uri, "change_badge", null, extras);
                break;
        }
        return isOk;
    }


    private static boolean setOppo(Context context, @Nullable Notification notification, int badgeNum) {
        boolean isOk = false;
        String brand = APKInfo.getInstance().getBrand();
        switch (brand) {
            case "oppo":
                String colorOs = APKInfo.getInstance().getSYSManufacturerUI("ro.build.version.oplusrom", "");
                if (TextUtils.isEmpty(colorOs)) {
                    colorOs = APKInfo.getInstance().getSYSManufacturerUI("ro.build.version.opporom", "");
                }
                if (!TextUtils.isEmpty(colorOs)) {
                    isOk = oppoColorOS(context, badgeNum);
                } else {
                    isOk = androidSys(notification, badgeNum);
                }
                break;
            case "realme":
                //真我   realme 1（印度首发）2018.05ColorOS 5.1 / Android 8.1
                //直接使用 原生的
                isOk = androidSys(notification, badgeNum);
                break;
            case "oneplus":
                //一加
                // 国内版 ColorOS（2022 年至今） ----------
                // 系统：ColorOS，2021 年一加并入 OPPO 后，国内一加直接改用 ColorOS
                // 属性：ro.build.version.oplusrom（OPLUS 合并后的新字段）
                // 示例：ColorOS 12.1    → "V12.1"
                //       ColorOS 14.0.1  → "V14.0.1"
                //       ColorOS 15.0.2  → "V15.0.2"
                String oplus = APKInfo.getInstance().getSYSManufacturerUI("ro.build.version.oplusrom", "");
                if (!oplus.isEmpty()) {
                    isOk = oppoColorOS(context, badgeNum);
                    break;
                }
                // 海外版 OxygenOS（2015 年至今） ----------
                // 系统：OxygenOS（氧 OS），一加海外机型专用，基于 Android
                // 属性：ro.build.version.oxygenos
                // 示例：OxygenOS 11.0.5   → "11.0.5"
                //      OxygenOS 13.1.0   → "13.1.0"
                //      OxygenOS 15.0.1   → "15.0.1"
                String oxygen = APKInfo.getInstance().getSYSManufacturerUI("ro.build.version.oxygenos", "");
                if (!oxygen.isEmpty()) {
                    isOk = androidSys(notification, badgeNum);
                    break;
                }
                // 老机型兜底：氢 OS / 早期 OxygenOS（2015 – 2021） ----------
                // 系统：国内 = HydrogenOS（氢 OS，2015–2021，2022 年停用）
                //       海外 = 早期 OxygenOS（部分老机型不写 oxygenos 字段）
                // 这两个系统当年都是基于 ColorOS 底层改皮，所以版本号常落在 opporom 里
                // 属性：ro.build.version.opporom
                // 示例：氢 OS 10.0.5  → "H2OS V10.0.5" 或 "V10.0.5"
                //       早期氧 OS 9.x → "V9.0.7"
                String oppo = APKInfo.getInstance().getSYSManufacturerUI("ro.build.version.opporom", "");
                if (!oppo.isEmpty()) {
                    isOk = androidSys(notification, badgeNum);
                    break;
                }
                // 最后一层：OTA 完整版本串 ----------
                // 系统：以上字段都没有时，部分机型只在 OTA 字段里带版本信息
                // 属性：ro.build.version.ota
                // 示例：OxygenOS 13.0 → "OnePlus 10T OxygenOS 13.0.1_20230105"
                //       氢 OS 11 时代 → "HydrogenOS 11.0.3.3_OTA_20210501"
                // 注意：这是长串，结论不干净，只适合上报/展示，不适合直接做版本比较
                String ota = APKInfo.getInstance().getSYSManufacturerUI("ro.build.version.ota", "");
                if (!ota.isEmpty()) {
                    isOk = androidSys(notification, badgeNum);
                    break;
                }
                //都不是
                isOk = androidSys(notification, badgeNum);
                break;
        }
        return isOk;
    }

    private static boolean oppoColorOS(Context context, int badgeNum) {
        //仅 ColorOS 16 及以上调用角标接口，版本读取失败时返回 false。
        String colorOs = APKInfo.getInstance().getSYSManufacturerUI("ro.build.version.oplusrom", "");
        if (TextUtils.isEmpty(colorOs)) {
            colorOs = APKInfo.getInstance().getSYSManufacturerUI("ro.build.version.opporom", "");
        }
        if (TextUtils.isEmpty(colorOs)) {
            return false;
        }
        //colorOs: 得到形如 "V14.0.1" / "V15.0.2" / "V12.1"
        int colorOsMajorVersion;
        try {
            colorOsMajorVersion = Integer.parseInt(colorOs.trim()
                    .replaceFirst("^[vV]", "").split("\\.")[0]);
        } catch (RuntimeException e) {
            Logx.d("BadgeUtile", "ColorOS 版本解析失败：" + e.getMessage());
            return false;
        }
        if (colorOsMajorVersion < 16) {
            return false;
        }
        Bundle extras = new Bundle();
        extras.putInt("app_badge_count", badgeNum);
        Log.d("BadgeUtile", "set oplus badge count:" + badgeNum);
        Uri uri = Uri.parse("content://com.android.badge/badge");
        boolean isOk = callRes(context, uri, "setAppBadgeCount", null, extras);
        return isOk;
    }

    private static boolean setVivo(Context context, int badgeNum) {
        boolean isOk = false;
        String brand = APKInfo.getInstance().getBrand();
        switch (brand) {
            case "iqoo":
                //爱酷 没有单独 说明 默认同vivo
            case "vivo":
                //维沃
                //Funtouch OS 版本
                // 系统名："Funtouch" / "vos"（海外）/ "OriginOS"
                String osName = APKInfo.getInstance().getSYSManufacturerUI("ro.vivo.os.name", "");
                if (!TextUtils.isEmpty(osName)) {
                    if (osName.contains("Funtouch")) {
                        //国内： FuntouchOS 全系
                        //内销：currentOsName:Funtouch、currentOsVersion:12.0 以上支持新接口
                        isOk = setVivoFuntouchOS(context, badgeNum);
                        break;
                    }
                    if (osName.contains("vos")) {
                        //海外：vos
                        //外销：currentOsName: vos、currentOsVersion:2.0 以上支持新接口
                        isOk = setVivoVos(context, badgeNum);
                        break;
                    }

                    if (osName.contains("Origin")) {
                        //Origin OS 是新接口
                        isOk = setVivoOriginOS(context, badgeNum);
                        break;
                    }
                }
                break;


        }
        return isOk;
    }

    //国内： FuntouchOS 全系 其中 12.0 以上支持新接口
    private static boolean setVivoFuntouchOS(Context context, int badgeNum) {
        // 系统名："Funtouch" / "vos"（海外）/ "OriginOS"
        String osName = APKInfo.getInstance().getSYSManufacturerUI("ro.vivo.os.name", "");
        if (TextUtils.isEmpty(osName)) {
            return false;
        }
        if (!osName.contains("Funtouch")) {
            return false;
        }
        String osVersion = APKInfo.getInstance().getSYSManufacturerUI("ro.vivo.os.version", "");
        int osMajorVersion;
        try {
            osMajorVersion = Integer.parseInt(osVersion.trim().split("\\.")[0]);
        } catch (RuntimeException e) {
            Logx.d("BadgeUtile", "Funtouch OS 版本解析失败：" + e.getMessage());
            return false;
        }
        if (osMajorVersion >= 12) {
            // 12.0 以上用新接口
            return setVivoOriginOS(context, badgeNum);
        }
        ComponentName launcher = getLauncher(context);
        if (launcher == null) {
            return false;
        }
        Intent intent = new Intent("launcher.action.CHANGE_APPLICATION_NOTIFICATION_NUM");
        intent.putExtra("packageName", context.getPackageName());
        intent.putExtra("className", launcher.getClassName());
        intent.putExtra("notificationNum", badgeNum);
        //FLAG_RECEIVER_INCLUDE_BACKGROUND 为隐藏常量；Android 8.0 起旧广播需要此标志。
        intent.addFlags(0x01000000);
        try {
            context.sendBroadcast(intent);
            return true;
        } catch (Exception e) {
            Logx.d("BadgeUtile", "Funtouch OS 角标广播发送失败：" + e.getMessage());
            return false;
        }
    }

    //海外： vos   2.0 以上支持新接口
    private static boolean setVivoVos(Context context, int badgeNum) {
        String osName = APKInfo.getInstance().getSYSManufacturerUI("ro.vivo.os.name", "");
        if (TextUtils.isEmpty(osName) || !osName.contains("vos")) {
            return false;
        }
        String osVersion = APKInfo.getInstance().getSYSManufacturerUI("ro.vivo.os.version", "");
        int osMajorVersion;
        try {
            osMajorVersion = Integer.parseInt(osVersion.trim().split("\\.")[0]);
        } catch (RuntimeException e) {
            Logx.d("BadgeUtile", "vivo vos 版本解析失败：" + e.getMessage());
            return false;
        }
        if (osMajorVersion >= 2) {
            // 2.0 以上用新接口
            return setVivoOriginOS(context, badgeNum);
        }
        ComponentName launcher = getLauncher(context);
        if (launcher == null) {
            return false;
        }
        Intent intent = new Intent("launcher.action.CHANGE_APPLICATION_NOTIFICATION_NUM");
        intent.putExtra("packageName", context.getPackageName());
        intent.putExtra("className", launcher.getClassName());
        intent.putExtra("notificationNum", badgeNum);
        intent.addFlags(0x01000000);
        try {
            context.sendBroadcast(intent);
            return true;
        } catch (Exception e) {
            Logx.d("BadgeUtile", "vivo vos 角标广播发送失败：" + e.getMessage());
            return false;
        }
    }

    //是新接口
    private static boolean setVivoOriginOS(Context context, int badgeNum) {
        ComponentName launcher = getLauncher(context);
        if (launcher == null) {
            return false;
        }
        Bundle extras = new Bundle();
        extras.putString("package", context.getPackageName());
        extras.putString("class", launcher.getClassName());
        extras.putInt("badgenumber", badgeNum);
        Uri uri = Uri.parse("content://com.vivo.abe.provider.launcher.notification.num");
        try (ContentProviderClient client = context.getContentResolver()
                .acquireUnstableContentProviderClient(uri)) {
            if (client == null) {
                Logx.d("BadgeUtile", "vivo 角标接口不可用");
                return false;
            }
            Bundle result = client.call("change_badge", null, extras);
            int resultCode = result == null ? -1 : result.getInt("result", -1);
            if (resultCode != 0) {
                //1022/1023：权限问题；2004/2005：全局或应用角标开关关闭。
                Logx.d("BadgeUtile", "vivo 设置角标失败，result=" + resultCode);
            }
            return resultCode == 0;
        } catch (Exception e) {
            Logx.d("BadgeUtile", "vivo 角标接口调用失败：" + e.getMessage());
        }
        return false;
    }

    //必须要有通知
    //点击应用图标后，会默认隐藏掉应用图标角标。重新显示有两种方式：
    //① 发一条新的通知，其通知 ID 与之前发送的通知 ID 不重复。
    //② 更新已发送通知的 messageCount 值。
    private static boolean setXiaomi(@Nullable Notification notification, int badgeNum) {

        boolean isOk = false;
        String brand = APKInfo.getInstance().getBrand();
        switch (brand) {
            case "redmi":
                //也只有MIUI系统和 澎湃 OS 系统   走小米的
            case "poco":
                //也只有MIUI系统和 澎湃 OS 系统   走小米的
            case "xiaomi":
                //判断是不是MIUI系统  V14
                String miuiVersion = APKInfo.getInstance().getSYSManufacturerUI("ro.miui.ui.version.name", "");
                if (!TextUtils.isEmpty(miuiVersion)) {
                    //是MIUI系统
                    isOk = xiaomiMIUI(notification, badgeNum);
                }
                //`OS1.0.1.0` 或 `OS2.0.x.x`
                String osVersion = APKInfo.getInstance().getSYSManufacturerUI("ro.mi.os.version.name", "");
                if (!TextUtils.isEmpty(osVersion)) {
                    //是 澎湃 OS 系统
                    isOk = xiaomiHyperOS(notification, badgeNum);
                }
                if (TextUtils.isEmpty(miuiVersion) && TextUtils.isEmpty(osVersion)) {
                    //按原生系统处理
                    isOk = androidSys(notification, badgeNum);
                }
                break;

        }
        return isOk;
    }

    //仅处理 MIUI 系统的角标 （必须发送通知才会 更改角标）
    private static boolean xiaomiMIUI(@Nullable Notification notification, int badgeNum) {
        if (notification == null) {
            return false;
        }
        //判断是不是MIUI系统  V14
        String miuiVersion = APKInfo.getInstance().getSYSManufacturerUI("ro.miui.ui.version.name", "");
        if (TextUtils.isEmpty(miuiVersion)) {
            return false;
        }
        try {
            int miuiMajorVersion = Integer.parseInt(miuiVersion.replaceFirst("^[vV]", "").split("\\.")[0]);
            if (miuiMajorVersion >= 12) {
                //MIUI12及以后桌面应用角标适配方法:由于Google屏蔽了hideAPI的反射调用，因此MIUI12及以后可以使用notification.number
                notification.number = badgeNum;
                return true;
            }
            if (miuiMajorVersion < 6) {
                return false;
            }
            Field field = notification.getClass().getDeclaredField("extraNotification");
            Object extra = field.get(notification);
            if (extra != null) {
                extra.getClass().getDeclaredMethod("setMessageCount", int.class)
                        .invoke(extra, badgeNum);
                return true;
            } else {
                Logx.d("BadgeUtile", "MIUI 6～11 通知扩展为空，角标扩展设置失败");
            }

        } catch (Exception e) {
            Logx.d("BadgeUtile", "MIUI 角标设置失败：" + e.getMessage());
        }
        return false;
    }

    //仅处理 HyperOS 系统的角标
    private static boolean xiaomiHyperOS(@Nullable Notification notification, int badgeNum) {
        String osVersion = APKInfo.getInstance().getSYSManufacturerUI("ro.mi.os.version.name", "");
        //不是 澎湃 OS 系统
        if (TextUtils.isEmpty(osVersion)) {
            return false;
        }
        return androidSys(notification, badgeNum);
    }


    private static boolean setMeizu(Context context, int badgeNum) {
        boolean isOk = false;
        String brand = APKInfo.getInstance().getBrand();
        switch (brand) {
            case "meizu":
                //魅族 全是Flyme系统
                //按 Flyme 官方文档调用本地角标接口，无需传入 Notification。
                ComponentName launcher = getLauncher(context);
                if (launcher == null) {
                    return false;
                }
                Bundle extras = new Bundle();
                extras.putString("package", context.getPackageName());
                extras.putString("class", launcher.getClassName());
                extras.putInt("badge_number", badgeNum);
                Uri uri = Uri.parse("content://com.meizu.flyme.launcher.app_extras/badge_extras");
                isOk = call(context, uri, "change_badge", null, extras);
                break;
        }
        return isOk;
    }

    private static boolean setSamsung(Context context, @Nullable Notification notification, int badgeNum) {
        boolean isOk = false;
        String brand = APKInfo.getInstance().getBrand();
        switch (brand) {
            case "samsung":
                //三星
                //设置通知数量，需正常发布或更新通知；返回 true 仅表示已设置参数，不保证桌面采用指定数字。
                isOk = androidSys(notification, badgeNum);
                if (isOk) {
                    /*ComponentName launcher = getLauncher(context);
                    if (launcher != null) {
                        String launcherClassName = launcher.getClassName();
                        Intent intent = new Intent("android.intent.action.BADGE_COUNT_UPDATE");
                        intent.putExtra("badge_count", badgeNum);
                        intent.putExtra("badge_count_package_name", context.getPackageName());
                        intent.putExtra("badge_count_class_name", launcherClassName);
                        context.sendBroadcast(intent);
                    }*/
                }
                break;
        }
        return isOk;
    }

    private static boolean call(Context context, Uri uri, String tag1, String tag2, Bundle extras) {
        boolean isOk = false;
        try {
            context.getContentResolver().call(uri, tag1, tag2, extras);
            isOk = true;
        } catch (Exception e) {
            Logx.d("BadgeUtile", "角标接口调用失败：" + e.getMessage());
        }
        return isOk;
    }

    private static boolean callRes(Context context, Uri uri, String tag1, String tag2, Bundle extras) {
        boolean isOk = false;
        try {
            Bundle res = context.getContentResolver().call(uri, tag1, tag2, extras);
            if (res != null) {
                isOk = true;
            }
        } catch (Exception e) {
            Logx.d("BadgeUtile", "角标接口调用失败：" + e.getMessage());
        }
        return isOk;
    }

    //走原生 （必须发送通知才会 更改角标）
    private static boolean androidSys(@Nullable Notification notification, int badgeNum) {
        if (notification == null) {
            return false;
        }
        notification.number = badgeNum;
        return true;
    }
}
