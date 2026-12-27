package com.jm.nativeglass;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.PixelCopy;
import android.view.WindowInsets;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebView;
import android.widget.PopupWindow;
import android.widget.TextView;

import org.json.JSONArray;

/**
 * Attaches the native AndroidLiquidGlass bottom bar over the Capacitor WebView.
 * The web React bottom nav is hidden and used as the navigation source of truth.
 */
public final class GlassOverlay {
    private static final String TAG = "JmNativeGlass";
    private static final String PREFS_NAME = "jm_native_glass";
    private static final String PREF_TAB_MASK = "tab_mask";

    private static GlassOverlay sInstance;

    private static final String BRIDGE_JS =
            "(function(){try{"
            + "var cache=null;var find=function(){if(cache&&cache.el&&cache.el.isConnected)return cache.el;cache=null;var a=document.querySelectorAll(\"div.bg-bbk\");for(var i=0;i<a.length;i++){var e=a[i];if(!e.classList.contains(\"min-h-[6rem]\"))continue;var p=e.parentElement;if(p&&p.classList.contains(\"bottom-0\")){cache={el:e};return e;}}return null;};"
            + "if(!window.__jmGlass){window.__jmGlass={};"
            + "window.__jmGlass.pageHidden=function(){try{var p=location.pathname||\"\";return p===\"/comic/detail\"||p.indexOf(\"/comic/detail/\")===0;}catch(e){return false;}};"
            + "window.__jmGlass.state=function(){var h=window.__jmGlass.pageHidden()?1:0;var b=find();var dk=document.documentElement.classList.contains(\"dark\")?1:0;if(!b)return \"-2|||||||\"+dk+\"|\"+h;var idx=-1,ls=[];var ch=b.children;for(var i=0;i<ch.length;i++){var c=ch[i];if(c.tagName!==\"A\")continue;var l=\"\";for(var j=0;j<c.children.length;j++){if(c.children[j].tagName===\"SPAN\"){l=c.children[j].textContent||\"\";break;}}ls.push(l);if(c.classList.contains(\"text-og\"))idx=ls.length-1;}return idx+\"|\"+ls.join(\"|\")+\"|\"+dk+\"|\"+h;};"
            + "window.__jmGlass.select=function(i){var b=find();if(!b)return false;var k=0;for(var j=0;j<b.children.length;j++){var c=b.children[j];if(c.tagName!==\"A\")continue;if(k===i){c.click();return true;}k++;}return false;};"
            + "window.__jmGlass.hide=function(){var a=document.querySelectorAll(\"div.bg-bbk\");for(var i=0;i<a.length;i++){var e=a[i];if(!e.classList.contains(\"min-h-[6rem]\"))continue;var p=e.parentElement;if(p&&p.classList.contains(\"bottom-0\")){if(p.style.getPropertyValue(\"display\")!==\"none\"||p.style.getPropertyPriority(\"display\")!==\"important\"){p.style.setProperty(\"display\",\"none\",\"important\");}}}};"
            + "window.__jmGlass.hide();"
            + "window.__jmGlass.openMember=function(){try{var as=document.querySelectorAll('a');for(var i=0;i<as.length;i++){var h=as[i].getAttribute('href');if(h==='/member'){as[i].click();return true;}}location.href='/member';return true;}catch(e){return false;}};"
            + "window.__jmGlass.settings=function(){try{var bridge=window.JMGlassBridge;if(!bridge||!bridge.openTabSettings)return;var existing=document.querySelector('li[data-jm-native-setting=yes]');var anchor=null;if(!existing){var uls=document.querySelectorAll('ul.pt-1.text-base');for(var i=0;i<uls.length&&!anchor;i++){var rows=uls[i].querySelectorAll('li.bg-white');for(var j=0;j<rows.length;j++){if(rows[j].getAttribute('data-jm-native-setting')==='yes')continue;if(rows[j].querySelector('div.text-og button')){anchor=rows[j];break;}}}if(!anchor)return;}var lang=(localStorage.getItem('lang')||'').toLowerCase();var langCode=localStorage.getItem('langCode')||'';var langMode=(lang==='en'||(document.documentElement.lang||'').toLowerCase().indexOf('en')===0)?2:((langCode==='0'||lang==='tw'||lang==='zh-tw')?0:1);var title=langMode===1?'底部栏显示项':(langMode===2?'Bottom bar items':'底部欄顯示項');var choose=langMode===1?'选择':(langMode===2?'Choose':'選擇');if(existing){var span=existing.querySelector('span');var btn=existing.querySelector('button');if(span)span.textContent=title;if(btn)btn.textContent=choose;return;}var row=document.createElement('li');row.className='bg-white flex justify-between items-center px-4 py-2 my-1 dark:bg-nbk';row.setAttribute('data-jm-native-setting','yes');var label=document.createElement('span');label.className='text-bbk dark:text-tgy';label.textContent=title;var button=document.createElement('button');button.className='text-og';button.textContent=choose;button.addEventListener('click',function(ev){ev.preventDefault();ev.stopPropagation();try{bridge.openTabSettings(langMode);}catch(e){}});row.appendChild(label);row.appendChild(button);anchor.parentNode.insertBefore(row,anchor.nextSibling);}catch(e){}};"
            + "window.__jmGlass.pushState=function(){try{var s=window.__jmGlass.state();if(s===window.__jmGlass._lastState)return;window.__jmGlass._lastState=s;if(window.JMGlassBridge&&window.JMGlassBridge.onTabState)window.JMGlassBridge.onTabState(s);}catch(e){}};"
            + "window.__jmGlass.sync=function(){try{window.__jmGlass.observe();window.__jmGlass.hide();window.__jmGlass.settings();window.__jmGlass.pushState();}catch(e){}};"
            + "if(!window.__jmGlassEvents){window.__jmGlassEvents=true;var pending=0;var schedule=function(){if(pending)return;pending=setTimeout(function(){pending=0;try{window.__jmGlass.observe();window.__jmGlass.hide();window.__jmGlass.settings();window.__jmGlass.pushState();}catch(e){}},120);};var barObs=null,barEl=null;window.__jmGlass.observe=function(){try{var b=find();if(b===barEl)return;if(barObs){barObs.disconnect();barObs=null;}barEl=b;if(b&&window.MutationObserver){barObs=new MutationObserver(schedule);barObs.observe(b,{attributes:true,attributeFilter:['class'],childList:true,subtree:true,characterData:true});}}catch(e){}};if(window.MutationObserver){try{var themeObs=new MutationObserver(schedule);themeObs.observe(document.documentElement,{attributes:true,attributeFilter:['class']});}catch(e){}}try{var p=history.pushState,r=history.replaceState;var wrap=function(fn){return function(){var ret=fn.apply(this,arguments);setTimeout(function(){try{window.__jmGlass.hide();window.__jmGlass.pushState();}catch(e){}schedule();},0);return ret;};};history.pushState=wrap(p);history.replaceState=wrap(r);}catch(e){}var onRoute=function(){try{window.__jmGlass.pushState();}catch(e){}schedule();};window.addEventListener('popstate',onRoute);window.addEventListener('hashchange',onRoute);window.__jmGlass.observe();if(!find()&&window.MutationObserver){try{var bootObs=new MutationObserver(function(){if(find()){bootObs.disconnect();schedule();}});bootObs.observe(document.body,{childList:true,subtree:true});}catch(e){}}window.__jmGlass.hide();window.__jmGlass.settings();window.__jmGlass.pushState();}"
+ "if(!document.getElementById(\"jm-native-hide\")){var hs=document.createElement(\"style\");hs.id=\"jm-native-hide\";hs.textContent=\"div.fixed.bottom-0.z-30,div.fixed.bottom-0:has(>div.bg-bbk),div.fixed.bottom-0.left-0.right-0.w-full.z-30{display:none!important;}\";document.head.appendChild(hs);}"
            + "if(!window.__jmGlassScroll){window.__jmGlassScroll=true;var lastD=0;var dirty=function(){var t=Date.now();if(t-lastD<50)return;lastD=t;try{if(window.JMGlassBridge&&window.JMGlassBridge.onBackdropDirty)window.JMGlassBridge.onBackdropDirty();}catch(e){}};window.addEventListener(\"scroll\",dirty,true);document.addEventListener(\"scroll\",dirty,true);document.addEventListener(\"touchmove\",dirty,{passive:true,capture:true});document.addEventListener(\"wheel\",dirty,{passive:true,capture:true});}"
            + "}"
            + "return window.__jmGlass.state();"
            + "}catch(e){return \"\";}})()";

    private static final String SYNC_JS =
            "(function(){try{if(window.__jmGlass){if(window.__jmGlass.sync)window.__jmGlass.sync();return \"1\";}return \"\";}catch(e){return \"\";}})()";

    private final Activity activity;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Dialog dialog;
    private GlassBarView barView;
    private WebView webView;
    private Application.ActivityLifecycleCallbacks lifecycleCallbacks;
    private Bitmap snapshot;
    private boolean bridgeReady;
    private boolean captureInFlight;
    private boolean destroyed;
    private boolean attached;
    private int selected = 0;
    private long ignorePollUntil;
    private long lastDirtyCapture;
    private boolean realtime;
    private RuntimeShader realtimeShader;
    private RenderEffect realtimeEffect;
    private volatile boolean barHidden;
    private boolean routeHidden;
    private int tabMask = 0x3F;
    private boolean webDarkTheme;
    private PopupWindow restoreChip;
    private String[] labels = {"首页", "分类", "游戏", "小电影", "评论区", "个人中心"};

    private GlassOverlay(Activity activity) {
        this.activity = activity;
    }

    public static void attach(Activity activity) {
        try {
            if (activity == null || Build.VERSION.SDK_INT < 29) return;
            if (sInstance != null && sInstance.activity == activity && !sInstance.destroyed) return;
            if (sInstance != null) sInstance.release();
            GlassOverlay overlay = new GlassOverlay(activity);
            sInstance = overlay;
            SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, 0);
            overlay.tabMask = prefs.getInt(PREF_TAB_MASK, 0x3F) & 0x3F;
            overlay.barHidden = overlay.tabMask == 0;
            overlay.registerLifecycle();
            overlay.handler.post(overlay.waitForWebView);
        } catch (Throwable t) {
            Log.e(TAG, "attach failed", t);
        }
    }

    private void tryEnableRealtime() {
        if (Build.VERSION.SDK_INT < 33 || realtime || routeHidden || webView == null || barView == null) return;
        try {
            Rect cap = barView.getCapsuleRectOnScreen();
            int ww = webView.getWidth();
            int wh = webView.getHeight();
            if (cap == null || cap.width() <= 8 || cap.height() <= 8 || ww <= 0 || wh <= 0) return;
            int[] wloc = new int[2];
            webView.getLocationOnScreen(wloc);
            float l = cap.left - wloc[0];
            float t = cap.top - wloc[1];
            float r = cap.right - wloc[0];
            float b = cap.bottom - wloc[1];
            if (r <= l || b <= t) return;
            if (realtimeShader == null) realtimeShader = new RuntimeShader(GlassShaders.REALTIME);
            float density = webView.getResources().getDisplayMetrics().density;
            realtimeShader.setFloatUniform("size", (float) ww, (float) wh);
            realtimeShader.setFloatUniform("capsule", l, t, r - l, b - t);
            realtimeShader.setFloatUniform("radius", (b - t) * 0.5f);
            realtimeShader.setFloatUniform("blurRadius", 8f * density);
            realtimeShader.setFloatUniform("refractionHeight", 10f * density);
            realtimeShader.setFloatUniform("refractionAmount", 4f * density);
            realtimeShader.setFloatUniform("saturation", 1.5f);
            realtimeEffect = RenderEffect.createRuntimeShaderEffect(realtimeShader, "content");
            webView.setRenderEffect(realtimeEffect);
            webView.invalidate();
            realtime = true;
            if (barView != null) barView.setRealtimeBackdrop(true);
        } catch (Throwable t) {
            Log.e(TAG, "realtime shader failed", t);
            realtime = false;
        }
    }

    private void updateRealtimeGeometry() {
        if (!realtime || webView == null || barView == null || Build.VERSION.SDK_INT < 33) return;
        try {
            Rect cap = barView.getCapsuleRectOnScreen();
            int ww = webView.getWidth();
            int wh = webView.getHeight();
            if (cap == null || ww <= 0 || wh <= 0) return;
            int[] wloc = new int[2];
            webView.getLocationOnScreen(wloc);
            float density = webView.getResources().getDisplayMetrics().density;
            realtimeShader.setFloatUniform("size", (float) ww, (float) wh);
            float rtLeft = cap.left - wloc[0];
            float rtTop = cap.top - wloc[1];
            float rtRight = cap.right - wloc[0];
            float rtBottom = cap.bottom - wloc[1];
            realtimeShader.setFloatUniform("capsule", rtLeft, rtTop, rtRight - rtLeft, rtBottom - rtTop);
            realtimeShader.setFloatUniform("radius", cap.height() * 0.5f);
            realtimeShader.setFloatUniform("blurRadius", 8f * density);
            realtimeShader.setFloatUniform("refractionHeight", 10f * density);
            realtimeShader.setFloatUniform("refractionAmount", 4f * density);
            realtimeShader.setFloatUniform("saturation", 1.5f);
            webView.setRenderEffect(RenderEffect.createRuntimeShaderEffect(realtimeShader, "content"));
            webView.invalidate();
        } catch (Throwable t) {
            Log.e(TAG, "realtime update failed", t);
        }
    }

    @JavascriptInterface
    public void onTabState(final String state) {
        handler.post(new Runnable() {
            @Override public void run() {
                bridgeReady = true;
                handleStateValue(state);
            }
        });
    }

    @JavascriptInterface
    public void onBackdropDirty() {
        handler.post(new Runnable() {
            @Override public void run() {
                requestCaptureSoon();
            }
        });
    }

    private void requestCaptureSoon() {
        long now = SystemClock.uptimeMillis();
        if (now - lastDirtyCapture < 45) return;
        lastDirtyCapture = now;
        captureOnce();
    }

    @JavascriptInterface
    public void openTabSettings(final int langMode) {
        handler.post(new Runnable() {
            @Override public void run() {
                showTabSettingsDialog(langMode);
            }
        });
    }

    private void saveTabMask(int mask) {
        try {
            activity.getSharedPreferences(PREFS_NAME, 0).edit().putInt(PREF_TAB_MASK, mask).apply();
        } catch (Throwable t) {
            Log.e(TAG, "save tab mask failed", t);
        }
    }

    private void applyTabMask(int mask) {
        if (destroyed) return;
        tabMask = mask & 0x3F;
        saveTabMask(tabMask);
        try {
            if (tabMask == 0) {
                barHidden = true;
                if (dialog != null) {
                    try {
                        if (dialog.isShowing()) dialog.dismiss();
                    } catch (Throwable ignored) {}
                    dialog = null;
                }
                barView = null;
                if (realtime) {
                    realtime = false;
                    if (webView != null) {
                        try {
                            webView.setRenderEffect(null);
                            webView.invalidate();
                        } catch (Throwable ignored) {}
                    }
                }
                realtime = false;
                if (!routeHidden) showRestoreChip();
            } else {
                barHidden = false;
                if (routeHidden) {
                    dismissRestoreChip();
                } else {
                    if (dialog == null || !dialog.isShowing()) {
                        showBar();
                    } else if (barView != null) {
                        barView.setTabMask(tabMask);
                    }
                    if ((tabMask & (1 << 5)) == 0) showRestoreChip();
                    else dismissRestoreChip();
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "apply tab mask failed", t);
        }
    }

    private void applyRouteVisibility(boolean hidden) {
        if (routeHidden == hidden) return;
        routeHidden = hidden;
        try {
            if (hidden) {
                if (realtime && webView != null) {
                    try {
                        webView.setRenderEffect(null);
                        webView.invalidate();
                    } catch (Throwable ignored) {}
                }
                realtime = false;
                // 保留 Dialog/底栏实例，只切换可见性，避免每次进出详情页重建 Dialog 和 Shader
                if (barView != null) barView.setVisibility(View.GONE);
                if (dialog != null && dialog.getWindow() != null) {
                    dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
                }
                dismissRestoreChip();
            } else if (!destroyed) {
                if (tabMask != 0) {
                    if (dialog == null || !dialog.isShowing() || barView == null) {
                        showBar();
                    } else {
                        if (dialog.getWindow() != null) {
                            dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
                        }
                        barView.setVisibility(View.VISIBLE);
                        if (Build.VERSION.SDK_INT >= 33) {
                            barView.post(new Runnable() {
                                @Override public void run() {
                                    tryEnableRealtime();
                                }
                            });
                        }
                    }
                    if ((tabMask & (1 << 5)) == 0) showRestoreChip();
                    else dismissRestoreChip();
                } else {
                    showRestoreChip();
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "apply route visibility failed", t);
        }
    }

    private void showTabSettingsDialog(int langMode) {
        try {
            final String[] names = new String[6];
            final boolean[] checked = new boolean[6];
            for (int i = 0; i < 6; i++) {
                String label = labels[i];
                names[i] = (label == null || label.isEmpty()) ? String.valueOf(i + 1) : label;
                checked[i] = (tabMask & (1 << i)) != 0;
            }
            String title;
            String ok;
            String cancel;
            if (langMode == 1) {
                title = "底部栏显示项";
                ok = "确定";
                cancel = "取消";
            } else if (langMode == 2) {
                title = "Bottom bar items";
                ok = "OK";
                cancel = "Cancel";
            } else {
                title = "底部欄顯示項";
                ok = "確定";
                cancel = "取消";
            }
            new AlertDialog.Builder(activity)
                    .setTitle(title)
                    .setMultiChoiceItems(names, checked, new DialogInterface.OnMultiChoiceClickListener() {
                        @Override public void onClick(DialogInterface d, int which, boolean isChecked) {
                            checked[which] = isChecked;
                        }
                    })
                    .setPositiveButton(ok, new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface d, int which) {
                            int mask = 0;
                            for (int i = 0; i < 6; i++) if (checked[i]) mask |= 1 << i;
                            applyTabMask(mask);
                        }
                    })
                    .setNegativeButton(cancel, null)
                    .show();
        } catch (Throwable t) {
            Log.e(TAG, "tab settings dialog failed", t);
        }
    }

    private void showRestoreChip() {
        if (restoreChip != null && restoreChip.isShowing()) return;
        try {
            View decor = activity.getWindow().getDecorView();
            int nav = navigationBarInset(decor);
            float density = activity.getResources().getDisplayMetrics().density;
            int size = Math.round(38f * density);

            TextView chip = new TextView(activity);
            GradientDrawable background = new GradientDrawable();
            background.setShape(GradientDrawable.OVAL);
            background.setColor(0x33404040);
            background.setStroke(Math.max(1, Math.round(density)), 0x55FFFFFF);
            chip.setBackground(background);
            chip.setText("≡");
            chip.setTextColor(0xCCFFFFFF);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            chip.setGravity(Gravity.CENTER);
            chip.setContentDescription("打开设置");
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    openSettingsFromChip();
                }
            });

            PopupWindow popup = new PopupWindow(chip, size, size, false);
            popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            popup.setOutsideTouchable(false);
            popup.setFocusable(false);
            popup.setClippingEnabled(false);
            boolean barVisible = dialog != null && dialog.isShowing() && barView != null;
            int y = Math.round(26f * density) + nav;
            if (barVisible) y = Math.round((6f + 54f + 16f + 14f) * density) + nav;
            popup.showAtLocation(decor, Gravity.BOTTOM | Gravity.END,
                    Math.round(18f * density), y);
            restoreChip = popup;
        } catch (Throwable t) {
            Log.e(TAG, "settings chip failed", t);
        }
    }

    private void openSettingsFromChip() {
        try {
            if (webView != null) {
                webView.evaluateJavascript(
                        "(function(){try{return window.__jmGlass&&window.__jmGlass.openMember?window.__jmGlass.openMember():false}catch(e){return false}})()",
                        null);
            }
        } catch (Throwable t) {
            Log.e(TAG, "open settings failed", t);
        }
    }

    private void dismissRestoreChip() {
        try {
            if (restoreChip != null) {
                if (restoreChip.isShowing()) restoreChip.dismiss();
            }
        } catch (Throwable ignored) {
        } finally {
            restoreChip = null;
        }
    }

    private void registerLifecycle() {
        lifecycleCallbacks = new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle b) {}
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityResumed(Activity a) {}
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {
                if (a == activity) release();
            }
        };
        try {
            activity.getApplication().registerActivityLifecycleCallbacks(lifecycleCallbacks);
        } catch (Throwable t) {
            lifecycleCallbacks = null;
        }
    }

    private final Runnable waitForWebView = new Runnable() {
        @Override
        public void run() {
            if (destroyed) return;
            try {
                View decor = activity.getWindow().getDecorView();
                WebView found = findWebView(decor);
                if (found == null || decor.getWidth() <= 0 || decor.getRootWindowInsets() == null) {
                    handler.postDelayed(this, 150);
                    return;
                }
                webView = found;
                try {
                    webView.addJavascriptInterface(GlassOverlay.this, "JMGlassBridge");
                } catch (Throwable ignored) {}
                handler.post(pollRunnable);
                handler.postDelayed(captureRunnable, 120);
                if (Build.VERSION.SDK_INT >= 33) {
                    webView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                        @Override public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                                             int oldLeft, int oldTop, int oldRight, int oldBottom) {
                            if (realtime) updateRealtimeGeometry();
                        }
                    });
                }
                if (tabMask == 0) {
                    barHidden = true;
                    showRestoreChip();
                } else {
                    barHidden = false;
                    showBar();
                    if ((tabMask & (1 << 5)) == 0) showRestoreChip();
                }
                attached = true;
            } catch (Throwable t) {
                Log.e(TAG, "waitForWebView failed", t);
                if (!destroyed) handler.postDelayed(this, 700);
            }
        }
    };

    private WebView findWebView(View root) {
        if (root instanceof WebView) return (WebView) root;
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                WebView found = findWebView(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private int navigationBarInset(View decor) {
        try {
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets == null) return 0;
            if (Build.VERSION.SDK_INT >= 30) {
                return insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
            }
            return insets.getSystemWindowInsetBottom();
        } catch (Throwable t) {
            return 0;
        }
    }

    private void showBar() {
        View decor = activity.getWindow().getDecorView();
        int navInset = navigationBarInset(decor);
        float density = activity.getResources().getDisplayMetrics().density;
        int height = Math.round((6f + 54f + 16f) * density) + navInset;

        barView = new GlassBarView(activity, new GlassBarView.Callback() {
            @Override public void onTabSelected(int index) {
                handleTabSelected(index);
            }
        });
        barView.setNavInset(navInset);
        barView.setLabels(labels);
        barView.setSelected(selected);
        barView.setDarkTheme(webDarkTheme);
        barView.setTabMask(tabMask);

        Dialog d = new Dialog(activity, android.R.style.Theme_Translucent_NoTitleBar);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setCancelable(false);
        d.setCanceledOnTouchOutside(false);
        d.setContentView(barView, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, height));

        Window window = d.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0f);
            window.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                    | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
            window.setGravity(Gravity.BOTTOM | Gravity.START);
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, height);
        }

        d.show();
        if (window != null) window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, height);
        dialog = d;
        attached = true;
        if (Build.VERSION.SDK_INT >= 33) {
            barView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                                     int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    if (realtime) updateRealtimeGeometry();
                    else tryEnableRealtime();
                }
            });
            barView.post(new Runnable() {
                @Override public void run() {
                    tryEnableRealtime();
                }
            });
        }
    }

    private final Runnable pollRunnable = new Runnable() {
        @Override
        public void run() {
            if (destroyed) return;
            try {
                if (webView == null) {
                    handler.postDelayed(this, 400);
                    return;
                }
                String js = bridgeReady ? SYNC_JS : BRIDGE_JS;
                webView.evaluateJavascript(js, new ValueCallback<String>() {
                    @Override public void onReceiveValue(String value) {
                        String v = unquote(value);
                        bridgeReady = !v.isEmpty();
                    }
                });
            } catch (Throwable t) {
                Log.e(TAG, "poll failed", t);
            }
            if (!destroyed) handler.postDelayed(this, 2500);
        }
    };

    private static String unquote(String value) {
        if (value == null) return "";
        String v = value.trim();
        if (v.equals("null") || v.isEmpty()) return "";
        try {
            JSONArray arr = new JSONArray("[" + v + "]");
            return arr.optString(0, "");
        } catch (Throwable t) {
            if (v.length() >= 2 && v.charAt(0) == '"' && v.charAt(v.length() - 1) == '"') {
                return v.substring(1, v.length() - 1);
            }
            return v;
        }
    }

    private void handleState(String raw) {
        String value = unquote(raw);
        if (value.isEmpty()) {
            bridgeReady = false;
            return;
        }
        bridgeReady = true;
        handleStateValue(value);
    }

    private void handleStateValue(String value) {
        try {
            if (value == null || value.isEmpty()) return;
            String[] parts = value.split("\\|", -1);
            if (parts.length >= 1 + 6) {
                boolean hasLabels = !parts[1].isEmpty();
                boolean changed = false;
                if (hasLabels) {
                    for (int i = 0; i < 6; i++) {
                        if (!parts[i + 1].equals(labels[i])) { changed = true; break; }
                    }
                }
                if (changed) {
                    String[] newLabels = new String[6];
                    for (int i = 0; i < 6; i++) newLabels[i] = parts[i + 1];
                    labels = newLabels;
                    if (barView != null) barView.setLabels(labels);
                }
                if (parts.length >= 8) {
                    webDarkTheme = "1".equals(parts[7]);
                    if (barView != null) barView.setDarkTheme(webDarkTheme);
                }
                if (parts.length >= 9) {
                    applyRouteVisibility("1".equals(parts[8]));
                }
                if (!routeHidden && SystemClock.uptimeMillis() >= ignorePollUntil) {
                    int index;
                    try { index = Integer.parseInt(parts[0]); } catch (Throwable e) { index = -1; }
                    selected = index;
                    if (barView != null) barView.setSelected(index);
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "handleState failed", t);
        }
    }

    private void handleTabSelected(int index) {
        selected = index;
        ignorePollUntil = SystemClock.uptimeMillis() + 600;
        try {
            if (webView != null) {
                String js = "(function(){try{return window.__jmGlass?window.__jmGlass.select("
                        + index + "):false}catch(e){return false}})()";
                webView.evaluateJavascript(js, null);
            }
        } catch (Throwable t) {
            Log.e(TAG, "select failed", t);
        }
        handler.removeCallbacks(captureRunnable);
        handler.postDelayed(captureRunnable, 220);
    }

    private final Runnable captureRunnable = new Runnable() {
        @Override
        public void run() {
            if (destroyed) return;
            captureOnce();
            if (!destroyed) handler.postDelayed(this, 500);
        }
    };

    private void captureOnce() {
        if (realtime || barHidden || routeHidden) return;
        if (Build.VERSION.SDK_INT < 26 || captureInFlight || webView == null || barView == null
                || dialog == null || !dialog.isShowing() || activity.isFinishing()
                || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed()) || !webView.isShown()) return;
        try {
            Rect cap = barView.getCapsuleRectOnScreen();
            if (cap == null || cap.width() <= 2 || cap.height() <= 2) return;
            int[] winLoc = new int[2];
            activity.getWindow().getDecorView().getLocationOnScreen(winLoc);
            cap.offset(-winLoc[0], -winLoc[1]);
            View decor = activity.getWindow().getDecorView();
            Rect bounds = new Rect(0, 0, decor.getWidth(), decor.getHeight());
            if (!bounds.intersect(cap)) return;
            int width = cap.width();
            int height = cap.height();
            if (snapshot == null || snapshot.getWidth() != width || snapshot.getHeight() != height) {
                if (snapshot != null) snapshot.recycle();
                snapshot = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            }
            captureInFlight = true;
            PixelCopy.request(activity.getWindow(), cap, snapshot, new PixelCopy.OnPixelCopyFinishedListener() {
                @Override public void onPixelCopyFinished(int copyResult) {
                    captureInFlight = false;
                    if (copyResult == PixelCopy.SUCCESS && barView != null && !destroyed) {
                        barView.setSnapshot(snapshot);
                    }
                }
            }, handler);
        } catch (Throwable t) {
            captureInFlight = false;
            Log.e(TAG, "capture failed", t);
        }
    }

    private void release() {
        if (destroyed) return;
        destroyed = true;
        handler.removeCallbacksAndMessages(null);
        dismissRestoreChip();
        try {
            if (dialog != null) {
                if (dialog.isShowing()) dialog.dismiss();
                dialog = null;
            }
        } catch (Throwable ignored) {}
        try {
            if (lifecycleCallbacks != null) {
                activity.getApplication().unregisterActivityLifecycleCallbacks(lifecycleCallbacks);
                lifecycleCallbacks = null;
            }
        } catch (Throwable ignored) {}
        if (snapshot != null) {
            try { snapshot.recycle(); } catch (Throwable ignored) {}
            snapshot = null;
        }
        if (realtime && webView != null) {
            try { webView.setRenderEffect(null); } catch (Throwable ignored) {}
        }
        webView = null;
        barView = null;
        if (sInstance == this) sInstance = null;
    }
}
