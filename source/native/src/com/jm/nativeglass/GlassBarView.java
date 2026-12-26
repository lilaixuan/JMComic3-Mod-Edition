package com.jm.nativeglass;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Build;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/**
 * Native bottom bar using the AndroidLiquidGlass (Kyant0) effect pipeline:
 * vibrancy -> blur -> AGSL lens refraction / dispersion, plus a spring-driven
 * capsule slider with jelly elasticity and a gooey (metaball) sticky trail.
 */
final class GlassBarView extends View {
    interface Callback {
        void onTabSelected(int index);
    }

    private static final int TABS = 6;
    private static final String[] DEFAULT_LABELS = {
            "首页", "分类", "游戏", "小电影", "评论区", "个人中心"
    };
    private static final String[] ICON_PATHS = {
            "M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z",
            "M3 3h8v8H3zm10 0h8v8h-8zM3 13h8v8H3zm10 0h8v8h-8z",
            "M21 6H3c-1.1 0-2 .9-2 2v8c0 1.1.9 2 2 2h18c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2zm-10 7H8v3H6v-3H3v-2h3V9h2v3h3v2zm4.5 2c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zm4-3c-.83 0-1.5-.67-1.5-1.5S18.67 9 19.5 9s1.5.67 1.5 1.5-.67 1.5-1.5 1.5z",
            "M17 10.5V7c0-.55-.45-1-1-1H4c-.55 0-1 .45-1 1v10c0 .55.45 1 1 1h12c.55 0 1-.45 1-1v-3.5l4 4v-11l-4 4z",
            "M20 2H4c-1.1 0-1.99.9-1.99 2L2 22l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM9 11H7V9h2v2zm4 0h-2V9h2v2zm4 0h-2V9h2v2z",
            "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 3c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm0 14.2c-2.5 0-4.71-1.28-6-3.22.03-1.99 4-3.08 6-3.08 1.99 0 5.97 1.09 6 3.08-1.29 1.94-3.5 3.22-6 3.22z"
    };

    private static final int COLOR_TINT = 0x0A101014;
    private static final int COLOR_LENS_FILL = 0x12FFFFFF;
    private static final int COLOR_RIM = 0x16FFFFFF;
    private static final int COLOR_SELECTED = 0xFFFFB56B;
    private static final int COLOR_UNSELECTED = 0xB8FFFFFF;

    private final Callback callback;
    private final float density;
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint gooShapePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path[] icons = new Path[TABS];
    private final Path clipPath = new Path();
    private final Path lensClipPath = new Path();
    private final RectF capsule = new RectF();
    private final RectF lens = new RectF();
    private final RectF lensBase = new RectF();
    private final Rect capSrcRect = new Rect();
    private final Rect lensSrcRect = new Rect();
    private final Rect dstRect = new Rect();
    private final int touchSlop;

    private String[] labels = DEFAULT_LABELS.clone();
    private boolean darkTheme;
    private int selected = 0;
    private int tabMask = 0x3F;
    private int navInset;
    private boolean realtimeBackdrop;
    private Bitmap snapshot;
    private int snapshotGen = 0;
    private RenderNode capsuleNode;
    private RenderNode lensNode;
    private RenderNode gooNode;
    private RuntimeShader capsuleShader;
    private RuntimeShader lensShader;
    private RuntimeShader gooShader;
    private boolean shadersInitialized;
    private RenderEffect capsuleEffect;
    private RenderEffect lensEffect;
    private RenderEffect gooEffect;
    private int capsuleEffectW, capsuleEffectH, lensEffectW, lensEffectH;
    private RenderEffect capsuleAppliedEffect;
    private RenderEffect lensAppliedEffect;
    private int recordedCapsuleGen = -1;
    private int recordedCapsuleW, recordedCapsuleH;
    private int recordedLensGen = -1;
    private int recordedLensL, recordedLensT, recordedLensW, recordedLensH;
    private int recordedLensSrcL, recordedLensSrcT, recordedLensSrcR, recordedLensSrcB;
    private int recordedGooW = -1, recordedGooH = -1;
    private float slotWidth;

    private float downX, downY;
    private boolean dragging;
    private int dragStartIndex;
    private int nearestIndex;
    private boolean downInBar;

    // real-time spring state
    private float sliderPos = Float.NaN;
    private float sliderVel;
    private float sliderTarget = Float.NaN;
    private float trailPos = Float.NaN;
    private float trailVel;
    private boolean animating;
    private long lastFrameNanos;

    private final Choreographer.FrameCallback frameCallback = new Choreographer.FrameCallback() {
        @Override public void doFrame(long frameTimeNanos) {
            if (!animating) return;
            float dt;
            if (lastFrameNanos == 0) {
                dt = 1f / 60f;
            } else {
                dt = (frameTimeNanos - lastFrameNanos) / 1000000000f;
            }
            lastFrameNanos = frameTimeNanos;
            if (dt < 0.004f) dt = 0.004f;
            if (dt > 0.032f) dt = 0.032f;

            boolean moving = stepSprings(dt * 0.5f);
            moving |= stepSprings(dt * 0.5f);
            invalidate();
            if (moving) {
                Choreographer.getInstance().postFrameCallback(this);
            } else {
                animating = false;
                sliderPos = sliderTarget;
                sliderVel = 0f;
                trailPos = sliderTarget;
                trailVel = 0f;
                invalidate();
            }
        }
    };

    GlassBarView(Context context, Callback callback) {
        super(context);
        this.callback = callback;
        this.density = context.getResources().getDisplayMetrics().density;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();

        fillPaint.setStyle(Paint.Style.FILL);
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(dp(1f));
        iconPaint.setStyle(Paint.Style.FILL);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        labelPaint.setShadowLayer(dp(2f), 0, dp(1f), 0x80000000);
        iconPaint.setShadowLayer(dp(2f), 0, dp(1f), 0x66000000);
        bitmapPaint.setColor(Color.WHITE);
        gooShapePaint.setColor(Color.WHITE);
        glossPaint.setShader(new LinearGradient(0, dp(6f), 0, dp(60f),
                new int[]{0x16FFFFFF, 0x05FFFFFF, 0x00000000},
                new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        shadowPaint.setColor(0x06000000);
        shadowPaint.setShadowLayer(dp(12f), 0, dp(3f), 0x33000000);

        for (int i = 0; i < TABS; i++) {
            try {
                icons[i] = SvgPath.parse(ICON_PATHS[i]);
            } catch (Throwable ignored) {
                icons[i] = new Path();
            }
        }
        darkTheme = (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        applyTheme();
    }

    /** Theme follows the web app's dark class so text stays readable over light pages. */
    void setDarkTheme(boolean dark) {
        if (darkTheme == dark) return;
        darkTheme = dark;
        applyTheme();
        invalidate();
    }

    private void applyTheme() {
        if (darkTheme) {
            labelPaint.setShadowLayer(dp(2f), 0, dp(1f), 0x80000000);
            iconPaint.setShadowLayer(dp(2f), 0, dp(1f), 0x66000000);
            shadowPaint.setColor(0x06000000);
            shadowPaint.setShadowLayer(dp(12f), 0, dp(3f), 0x33000000);
        } else {
            labelPaint.setShadowLayer(dp(2f), 0, dp(1f), 0x99FFFFFF);
            iconPaint.setShadowLayer(dp(2f), 0, dp(1f), 0x88FFFFFF);
            shadowPaint.setColor(0x0A000000);
            shadowPaint.setShadowLayer(dp(12f), 0, dp(3f), 0x28000000);
        }
        if (gooShader != null && Build.VERSION.SDK_INT >= 33) {
            try {
                gooShader.setColorUniform("color", darkTheme ? 0x18FFFFFF : 0x12000000);
            } catch (Throwable ignored) {}
        }
    }

    private int selectedColor() {
        return darkTheme ? 0xFFFFB56B : 0xFFE8590C;
    }

    private int unselectedColor() {
        return darkTheme ? 0xB8FFFFFF : 0xFF262626;
    }

    private float dp(float v) {
        return v * density;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = Math.round(dp(6f + 54f + 16f)) + navInset;
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        sliderPos = Float.NaN;
        trailPos = Float.NaN;
        sliderVel = 0f;
        trailVel = 0f;
        sliderTarget = Float.NaN;
        animating = false;
        recordedCapsuleGen = -1;
        recordedLensGen = -1;
        recordedGooW = -1;
        recordedGooH = -1;
        capsuleEffect = null;
        lensEffect = null;
        capsuleAppliedEffect = null;
        lensAppliedEffect = null;
        gooEffect = null;
        gooNode = null;
        capsuleNode = null;
        lensNode = null;
        shadersInitialized = false;
        capsuleShader = null;
        lensShader = null;
        gooShader = null;
    }

    void setNavInset(int pixels) {
        if (navInset != pixels) {
            navInset = pixels;
            requestLayout();
        }
    }

    void setLabels(String[] newLabels) {
        if (newLabels == null || newLabels.length != TABS) return;
        boolean changed = false;
        for (int i = 0; i < TABS; i++) {
            if (!newLabels[i].equals(labels[i])) {
                changed = true;
                break;
            }
        }
        if (!changed) return;
        labels = newLabels.clone();
        invalidate();
    }

    void setSelected(int index) {
        if (dragging) return;
        if (index < -1) index = -1;
        if (index >= TABS) index = TABS - 1;
        if (selected == index) return;
        selected = index;
        if (index >= 0 && isVisible(index) && capsule.width() > 0) {
            startAnimation(targetForIndex(index));
        }
        invalidate();
    }

    boolean isDragging() {
        return dragging;
    }

    void setSnapshot(Bitmap bitmap) {
        snapshot = bitmap;
        snapshotGen++;
        invalidate();
    }

    boolean hasSnapshot() {
        return snapshot != null;
    }

    void setRealtimeBackdrop(boolean value) {
        if (realtimeBackdrop != value) {
            realtimeBackdrop = value;
            invalidate();
        }
    }

    void setTabMask(int mask) {
        mask &= 0x3F;
        if (tabMask == mask) return;
        tabMask = mask;
        invalidate();
    }

    private boolean isVisible(int index) {
        return index >= 0 && index < TABS && (tabMask & (1 << index)) != 0;
    }

    private int visibleCount() {
        int count = 0;
        for (int i = 0; i < TABS; i++) if (isVisible(i)) count++;
        return count;
    }

    private int indexAtSlot(int slot) {
        if (slot < 0) return -1;
        int s = 0;
        for (int i = 0; i < TABS; i++) {
            if (!isVisible(i)) continue;
            if (s == slot) return i;
            s++;
        }
        return -1;
    }

    private float targetForIndex(int index) {
        if (!isVisible(index) || slotWidth <= 0) return Float.NaN;
        int slot = 0;
        for (int i = 0; i < index; i++) if (isVisible(i)) slot++;
        return capsule.left + (slot + 0.5f) * slotWidth;
    }

    private void startAnimation(float target) {
        if (Float.isNaN(sliderPos)) {
            sliderPos = target;
            sliderVel = 0f;
            sliderTarget = target;
            trailPos = target;
            trailVel = 0f;
        }
        sliderTarget = target;
        if (!animating) {
            animating = true;
            lastFrameNanos = 0;
            Choreographer.getInstance().postFrameCallback(frameCallback);
        }
    }

    private boolean stepSprings(float dt) {
        final float k = 480f;
        final float ratio = 0.52f;
        final float c = 2f * ratio * (float) Math.sqrt(k);
        float a = -k * (sliderPos - sliderTarget) - c * sliderVel;
        sliderVel += a * dt;
        sliderPos += sliderVel * dt;

        final float k2 = 180f;
        final float ratio2 = 0.72f;
        final float c2 = 2f * ratio2 * (float) Math.sqrt(k2);
        float a2 = -k2 * (trailPos - sliderPos) - c2 * trailVel;
        trailVel += a2 * dt;
        trailPos += trailVel * dt;

        if (capsule.width() > 0 && slotWidth > 0) {
            float half = Math.max(dp(20f), (slotWidth - dp(6f)) * 0.5f);
            float min = capsule.left + half;
            float max = capsule.right - half;
            if (sliderPos < min) { sliderPos = min; if (sliderVel < 0) sliderVel = 0f; }
            if (sliderPos > max) { sliderPos = max; if (sliderVel > 0) sliderVel = 0f; }
            if (trailPos < min) { trailPos = min; if (trailVel < 0) trailVel = 0f; }
            if (trailPos > max) { trailPos = max; if (trailVel > 0) trailVel = 0f; }
        }

        return Math.abs(sliderPos - sliderTarget) > 0.3f
                || Math.abs(sliderVel) > 1.5f
                || Math.abs(trailPos - sliderPos) > 0.3f
                || Math.abs(trailVel) > 1.5f;
    }

    private void ensureShaders() {
        if (shadersInitialized) return;
        shadersInitialized = true;
        if (Build.VERSION.SDK_INT < 33) return;
        try {
            capsuleShader = new RuntimeShader(GlassShaders.REFRACTION);
            lensShader = new RuntimeShader(GlassShaders.DISPERSION);
            gooShader = new RuntimeShader(GlassShaders.GOO);
            gooShader.setFloatUniform("threshold", 0.46f);
            gooShader.setFloatUniform("softness", 0.16f);
            gooShader.setColorUniform("color", darkTheme ? 0x18FFFFFF : 0x12000000);
            RenderEffect blur = RenderEffect.createBlurEffect(dp(9f), dp(9f), Shader.TileMode.CLAMP);
            gooEffect = RenderEffect.createChainEffect(
                    RenderEffect.createRuntimeShaderEffect(gooShader, "content"), blur);
        } catch (Throwable t) {
            capsuleShader = null;
            lensShader = null;
            gooEffect = null;
        }
    }

    private RenderEffect effectFor(boolean isLens, int width, int height) {
        if (Build.VERSION.SDK_INT < 31 || width <= 0 || height <= 0) return null;
        if (isLens) {
            if (lensEffect != null && lensEffectW == width && lensEffectH == height) return lensEffect;
        } else {
            if (capsuleEffect != null && capsuleEffectW == width && capsuleEffectH == height) return capsuleEffect;
        }
        try {
            ColorMatrix cm = new ColorMatrix();
            cm.setSaturation(1.5f);
            ColorFilter vibrancy = new ColorMatrixColorFilter(cm);
            RenderEffect effect = RenderEffect.createColorFilterEffect(vibrancy);
            float blur = dp(isLens ? 2f : 8f);
            effect = RenderEffect.createBlurEffect(blur, blur, effect, Shader.TileMode.CLAMP);

            RuntimeShader shader = isLens ? lensShader : capsuleShader;
            if (Build.VERSION.SDK_INT >= 33 && shader != null) {
                float radius = height * 0.5f;
                shader.setFloatUniform("size", (float) width, (float) height);
                shader.setFloatUniform("offset", 0f, 0f);
                shader.setFloatUniform("cornerRadii", radius, radius, radius, radius);
                shader.setFloatUniform("refractionHeight", dp(isLens ? 10f : 18f));
                shader.setFloatUniform("refractionAmount", -dp(isLens ? 14f : 18f));
                shader.setFloatUniform("depthEffect", 0f);
                if (isLens) shader.setFloatUniform("chromaticAberration", 1f);
                effect = RenderEffect.createChainEffect(
                        RenderEffect.createRuntimeShaderEffect(shader, "content"), effect);
            }
            if (isLens) {
                lensEffect = effect;
                lensEffectW = width;
                lensEffectH = height;
            } else {
                capsuleEffect = effect;
                capsuleEffectW = width;
                capsuleEffectH = height;
            }
            return effect;
        } catch (Throwable t) {
            return null;
        }
    }

    private void recordNodeContent(RenderNode node, int left, int top, int width, int height,
                                   Rect src) {
        if (Build.VERSION.SDK_INT < 29) return;
        node.setPosition(left, top, left + width, top + height);
        RecordingCanvas canvas = node.beginRecording();
        dstRect.set(0, 0, width, height);
        canvas.drawBitmap(snapshot, src, dstRect, bitmapPaint);
        node.endRecording();
    }

    private void applyEffect(RenderNode node, boolean isLens, int width, int height) {
        if (Build.VERSION.SDK_INT < 31) return;
        RenderEffect effect = effectFor(isLens, width, height);
        RenderEffect applied = isLens ? lensAppliedEffect : capsuleAppliedEffect;
        if (effect != applied) {
            node.setRenderEffect(effect);
            if (isLens) lensAppliedEffect = effect;
            else capsuleAppliedEffect = effect;
        }
    }

    private Rect sourceRectFor(RectF region) {
        if (snapshot == null || capsule.width() <= 0 || capsule.height() <= 0) {
            lensSrcRect.setEmpty();
            return lensSrcRect;
        }
        float sx = snapshot.getWidth() / capsule.width();
        float sy = snapshot.getHeight() / capsule.height();
        int l = Math.round((region.left - capsule.left) * sx);
        int t = Math.round((region.top - capsule.top) * sy);
        int r = Math.round((region.right - capsule.left) * sx);
        int b = Math.round((region.bottom - capsule.top) * sy);
        l = Math.max(0, Math.min(snapshot.getWidth(), l));
        t = Math.max(0, Math.min(snapshot.getHeight(), t));
        r = Math.max(0, Math.min(snapshot.getWidth(), r));
        b = Math.max(0, Math.min(snapshot.getHeight(), b));
        if (r <= l) r = Math.min(snapshot.getWidth(), l + 1);
        if (b <= t) b = Math.min(snapshot.getHeight(), t + 1);
        lensSrcRect.set(l, t, r, b);
        return lensSrcRect;
    }

    private void drawGooTrail(Canvas canvas, float baseLensW, float baseLensH) {
        if (gooEffect == null || Build.VERSION.SDK_INT < 29) return;
        float lag = Math.abs(sliderPos - trailPos);
        if (lag < dp(1.2f)) return;
        if (gooNode == null) {
            gooNode = new RenderNode("jm-glass-goo");
            gooNode.setRenderEffect(gooEffect);
        }
        int gw = Math.max(1, Math.round(capsule.width()));
        int gh = Math.max(1, Math.round(capsule.height()));
        int gl = Math.round(capsule.left);
        int gt = Math.round(capsule.top);
        gooNode.setPosition(gl, gt, gl + gw, gt + gh);

        RecordingCanvas rc = gooNode.beginRecording();
        rc.translate(-gl, -gt);
        float cy = capsule.top + capsule.height() * 0.5f;
        float xMain = sliderPos;
        float xTrail = trailPos;
        float rMain = baseLensH * 0.5f;
        float rTrail = rMain * 0.28f;
        float yTop = cy - baseLensH * 0.5f;
        rc.drawRoundRect(xMain - baseLensW * 0.5f, yTop, xMain + baseLensW * 0.5f, yTop + baseLensH,
                rMain, rMain, gooShapePaint);
        rc.drawCircle(xTrail, cy, rTrail, gooShapePaint);
        int steps = 3;
        for (int i = 1; i <= steps; i++) {
            float t = i / (float) (steps + 1);
            float x = xTrail + (xMain - xTrail) * t;
            float r = rTrail + (rMain - rTrail) * t * 0.72f;
            float pinch = 1f - 0.32f * (float) Math.sin(Math.PI * t);
            rc.drawCircle(x, cy, Math.max(dp(2f), r * pinch), gooShapePaint);
        }
        gooNode.endRecording();
        canvas.drawRenderNode(gooNode);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float top = dp(6f);
        float bottom = h - navInset - dp(16f);
        float left = dp(10f);
        float right = w - dp(10f);
        if (right - left < dp(120f) || bottom - top < dp(24f)) return;

        capsule.set(left, top, right, bottom);
        int visible = visibleCount();
        if (visible <= 0) return;
        float radius = capsule.height() * 0.5f;
        slotWidth = capsule.width() / visible;

        float baseLensW = Math.max(dp(24f), slotWidth - dp(8f));
        float baseLensH = capsule.height() - dp(14f);
        float baseLensTop = capsule.top + (capsule.height() - baseLensH) * 0.5f;

        // initialise / keep the spring target in sync with the selected visible tab
        boolean selectedVisible = selected >= 0 && isVisible(selected);
        if (selectedVisible) {
            float target = targetForIndex(selected);
            if (!Float.isNaN(target)) {
                if (Float.isNaN(sliderPos)) {
                    sliderPos = target;
                    sliderVel = 0f;
                    sliderTarget = target;
                    trailPos = target;
                    trailVel = 0f;
                } else if (!dragging) {
                    if (!animating) {
                        if (Math.abs(sliderPos - target) > 0.5f) startAnimation(target);
                        else { sliderPos = target; sliderTarget = target; trailPos = target; trailVel = 0f; }
                    } else if (Math.abs(sliderTarget - target) > 0.5f) {
                        startAnimation(target);
                    }
                }
            }
        }
        if (Float.isNaN(sliderPos)) {
            int first = indexAtSlot(0);
            float target = first >= 0 ? targetForIndex(first) : capsule.left;
            sliderPos = target;
            sliderTarget = target;
            trailPos = target;
            sliderVel = 0f;
            trailVel = 0f;
        }

        ensureShaders();
        boolean hw = canvas.isHardwareAccelerated() && Build.VERSION.SDK_INT >= 29;

        clipPath.reset();
        clipPath.addRoundRect(capsule, radius, radius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clipPath);

        if (!realtimeBackdrop && snapshot != null) {
            if (hw) {
                if (Build.VERSION.SDK_INT >= 31) {
                    if (capsuleNode == null) capsuleNode = new RenderNode("jm-glass-capsule");
                    int cl = Math.round(capsule.left);
                    int ct = Math.round(capsule.top);
                    int cw = Math.max(1, Math.round(capsule.width()));
                    int ch = Math.max(1, Math.round(capsule.height()));
                    if (recordedCapsuleGen != snapshotGen || recordedCapsuleW != cw || recordedCapsuleH != ch) {
                        capSrcRect.set(0, 0, snapshot.getWidth(), snapshot.getHeight());
                        recordNodeContent(capsuleNode, cl, ct, cw, ch, capSrcRect);
                        recordedCapsuleGen = snapshotGen;
                        recordedCapsuleW = cw;
                        recordedCapsuleH = ch;
                    } else {
                        capsuleNode.setPosition(cl, ct, cl + cw, ct + ch);
                    }
                    applyEffect(capsuleNode, false, cw, ch);
                    canvas.drawRenderNode(capsuleNode);
                } else {
                    canvas.drawBitmap(snapshot, null, capsule, bitmapPaint);
                }
            } else {
                canvas.drawBitmap(snapshot, null, capsule, bitmapPaint);
            }
        }
        if (darkTheme) {
            fillPaint.setColor((!realtimeBackdrop && snapshot != null) ? COLOR_TINT : 0x2A101014);
        } else {
            fillPaint.setColor(0x38FFFFFF);
        }
        canvas.drawRoundRect(capsule, radius, radius, fillPaint);
        canvas.drawRoundRect(capsule, radius, radius, glossPaint);

        // gooey sticky trail behind the glass lens
        drawGooTrail(canvas, baseLensW, baseLensH);

        // spring-driven glass lens
        boolean showLens = dragging || selectedVisible || animating;
        int highlighted = dragging ? nearestIndex : selected;
        if (showLens && slotWidth > 0) {
            float speed = Math.abs(sliderVel);
            float lag = Math.abs(sliderPos - trailPos);
            float stretch = Math.min(dp(14f), speed * 0.008f + lag * 0.16f);
            if (dragging) stretch += Math.min(dp(10f), Math.abs(sliderTarget - sliderPos) * 0.35f);
            float lensW = baseLensW + stretch;
            float lensH = baseLensH * (1f - Math.min(0.08f, stretch / (baseLensW * 3.5f)));
            float lensTop = capsule.top + (capsule.height() - lensH) * 0.5f;
            lens.set(sliderPos - lensW * 0.5f, lensTop, sliderPos + lensW * 0.5f, lensTop + lensH);
            float lensRadius = lensH * 0.5f;

            lensBase.set(sliderPos - baseLensW * 0.5f, baseLensTop,
                    sliderPos + baseLensW * 0.5f, baseLensTop + baseLensH);

            lensClipPath.reset();
            lensClipPath.addRoundRect(lens, lensRadius, lensRadius, Path.Direction.CW);
            canvas.save();
            canvas.clipPath(lensClipPath);
            if (!realtimeBackdrop && snapshot != null) {
                Rect src = sourceRectFor(lensBase);
                if (hw && Build.VERSION.SDK_INT >= 31) {
                    if (lensNode == null) lensNode = new RenderNode("jm-glass-lens");
                    int ll = Math.round(lensBase.left);
                    int lt = Math.round(lensBase.top);
                    int lw = Math.max(1, Math.round(baseLensW));
                    int lh = Math.max(1, Math.round(baseLensH));
                    if (recordedLensGen != snapshotGen || recordedLensL != ll || recordedLensT != lt
                            || recordedLensW != lw || recordedLensH != lh
                            || recordedLensSrcL != src.left || recordedLensSrcT != src.top
                            || recordedLensSrcR != src.right || recordedLensSrcB != src.bottom) {
                        recordNodeContent(lensNode, ll, lt, lw, lh, src);
                        recordedLensGen = snapshotGen;
                        recordedLensL = ll;
                        recordedLensT = lt;
                        recordedLensW = lw;
                        recordedLensH = lh;
                        recordedLensSrcL = src.left;
                        recordedLensSrcT = src.top;
                        recordedLensSrcR = src.right;
                        recordedLensSrcB = src.bottom;
                    } else {
                        lensNode.setPosition(ll, lt, ll + lw, lt + lh);
                    }
                    lensNode.setPivotX(lw * 0.5f);
                    lensNode.setPivotY(lh * 0.5f);
                    lensNode.setScaleX(lensW / baseLensW);
                    lensNode.setScaleY(lensH / baseLensH);
                    applyEffect(lensNode, true, lw, lh);
                    canvas.drawRenderNode(lensNode);
                } else {
                    canvas.drawBitmap(snapshot, src, lens, bitmapPaint);
                }
            }
            fillPaint.setColor(darkTheme
                    ? ((!realtimeBackdrop && snapshot != null) ? COLOR_LENS_FILL : 0x16FFFFFF)
                    : 0x34FFFFFF);
            canvas.drawRoundRect(lens, lensRadius, lensRadius, fillPaint);
            canvas.drawRoundRect(lens, lensRadius, lensRadius, glossPaint);
            canvas.restore();
            rimPaint.setColor(darkTheme ? 0x24FFFFFF : 0x26000000);
            rimPaint.setStrokeWidth(dp(1f));
            canvas.drawRoundRect(lens, lensRadius, lensRadius, rimPaint);
        }

        canvas.restore();

        rimPaint.setColor(darkTheme ? COLOR_RIM : 0x16000000);
        rimPaint.setStrokeWidth(dp(1f));
        canvas.drawRoundRect(capsule, radius, radius, rimPaint);

        float iconSize = dp(22f);
        float iconCenterY = capsule.top + dp(19f);
        float baseline = capsule.top + dp(43f);
        labelPaint.setTextSize(sp(10.5f));
        int drawSlot = 0;
        for (int i = 0; i < TABS; i++) {
            if (!isVisible(i)) continue;
            float cx = capsule.left + (drawSlot + 0.5f) * slotWidth;
            boolean isSelected = i == highlighted;
            int color = isSelected ? selectedColor() : unselectedColor();
            iconPaint.setColor(color);
            labelPaint.setColor(color);
            iconPaint.setAlpha(isSelected ? 255 : 190);
            labelPaint.setAlpha(isSelected ? 255 : 200);
            canvas.save();
            canvas.translate(cx - iconSize * 0.5f, iconCenterY - iconSize * 0.5f);
            float scale = iconSize / 24f;
            canvas.scale(scale, scale);
            canvas.drawPath(icons[i], iconPaint);
            canvas.restore();
            String text = labels[i] == null ? "" : labels[i];
            canvas.drawText(text, cx, baseline, labelPaint);
            drawSlot++;
        }
    }

    Rect getCapsuleRectOnScreen() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return null;
        float top = dp(6f);
        float bottom = h - navInset - dp(16f);
        float left = dp(10f);
        float right = w - dp(10f);
        if (right <= left || bottom <= top) return null;
        int[] loc = new int[2];
        getLocationOnScreen(loc);
        return new Rect(
                Math.round(loc[0] + left), Math.round(loc[1] + top),
                Math.round(loc[0] + right), Math.round(loc[1] + bottom));
    }

    private float sp(float v) {
        return v * getResources().getDisplayMetrics().scaledDensity;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            if (visibleCount() <= 0) return false;
            downInBar = capsule.width() > 0 && y >= capsule.top - dp(6f) && y <= capsule.bottom + dp(6f);
            if (!downInBar) return false;
            downX = x;
            downY = y;
            dragging = false;
            dragStartIndex = (selected >= 0 && isVisible(selected)) ? selected : indexAtSlot(0);
            nearestIndex = dragStartIndex;
            return true;
        }
        if (!downInBar) return false;
        switch (action) {
            case MotionEvent.ACTION_MOVE: {
                float dx = x - downX;
                float dy = y - downY;
                if (!dragging && Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy) * 1.1f) {
                    dragging = true;
                    dragStartIndex = (selected >= 0 && isVisible(selected)) ? selected : indexAtSlot(0);
                }
                if (dragging) {
                    float half = Math.max(dp(20f), (slotWidth - dp(6f)) * 0.5f);
                    float center = Math.max(capsule.left + half, Math.min(capsule.right - half, x));
                    int slot = (int) Math.floor((x - capsule.left) / slotWidth);
                    if (slot < 0) slot = 0;
                    int count = visibleCount();
                    if (slot >= count) slot = count - 1;
                    int index = indexAtSlot(slot);
                    if (index >= 0) nearestIndex = index;
                    startAnimation(center);
                    invalidate();
                }
                return true;
            }
            case MotionEvent.ACTION_UP: {
                if (dragging) {
                    dragging = false;
                    int targetIndex = Math.max(0, Math.min(TABS - 1, nearestIndex));
                    selected = targetIndex;
                    startAnimation(targetForIndex(targetIndex));
                    invalidate();
                    if (callback != null) callback.onTabSelected(targetIndex);
                } else {
                    int slot = (int) Math.floor((x - capsule.left) / slotWidth);
                    int index = indexAtSlot(slot);
                    if (index >= 0) {
                        selected = index;
                        startAnimation(targetForIndex(index));
                        invalidate();
                        if (callback != null) callback.onTabSelected(index);
                    }
                }
                downInBar = false;
                return true;
            }
            case MotionEvent.ACTION_CANCEL: {
                if (dragging) {
                    dragging = false;
                    int targetIndex = (selected >= 0 && isVisible(selected)) ? selected : indexAtSlot(0);
                    if (targetIndex >= 0) startAnimation(targetForIndex(targetIndex));
                    invalidate();
                }
                downInBar = false;
                return true;
            }
            default:
                return true;
        }
    }
}
