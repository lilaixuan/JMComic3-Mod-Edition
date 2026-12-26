package com.jm.nativeglass;

/** AGSL shaders from Kyant0/AndroidLiquidGlass (Apache-2.0). */
final class GlassShaders {
    private GlassShaders() {}

    // RoundedRectRefractionShaderString (no dispersion)
    static final String REFRACTION =
        "uniform shader content;" + "\n" +
        "" + "\n" +
        "uniform float2 size;" + "\n" +
        "uniform float2 offset;" + "\n" +
        "uniform float4 cornerRadii;" + "\n" +
        "uniform float refractionHeight;" + "\n" +
        "uniform float refractionAmount;" + "\n" +
        "uniform float depthEffect;" + "\n" +
        "" + "\n" +
        "float radiusAt(float2 coord, float4 radii) {" + "\n" +
        "    if (coord.x >= 0.0) {" + "\n" +
        "        if (coord.y <= 0.0) return radii.y;" + "\n" +
        "        else return radii.z;" + "\n" +
        "    } else {" + "\n" +
        "        if (coord.y <= 0.0) return radii.x;" + "\n" +
        "        else return radii.w;" + "\n" +
        "    }" + "\n" +
        "}" + "\n" +
        "" + "\n" +
        "float sdRoundedRect(float2 coord, float2 halfSize, float radius) {" + "\n" +
        "    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));" + "\n" +
        "    float outside = length(max(cornerCoord, 0.0)) - radius;" + "\n" +
        "    float inside = min(max(cornerCoord.x, cornerCoord.y), 0.0);" + "\n" +
        "    return outside + inside;" + "\n" +
        "}" + "\n" +
        "" + "\n" +
        "float2 gradSdRoundedRect(float2 coord, float2 halfSize, float radius) {" + "\n" +
        "    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));" + "\n" +
        "    if (cornerCoord.x >= 0.0 || cornerCoord.y >= 0.0) {" + "\n" +
        "        return sign(coord) * normalize(max(cornerCoord, 0.0));" + "\n" +
        "    } else {" + "\n" +
        "        float gradX = step(cornerCoord.y, cornerCoord.x);" + "\n" +
        "        return sign(coord) * float2(gradX, 1.0 - gradX);" + "\n" +
        "    }" + "\n" +
        "}" + "\n" +
        "" + "\n" +
        "float circleMap(float x) {" + "\n" +
        "    return 1.0 - sqrt(1.0 - x * x);" + "\n" +
        "}" + "\n" +
        "" + "\n" +
        "half4 main(float2 coord) {" + "\n" +
        "    float2 halfSize = size * 0.5;" + "\n" +
        "    float2 centeredCoord = (coord + offset) - halfSize;" + "\n" +
        "    float radius = radiusAt(coord, cornerRadii);" + "\n" +
        "    " + "\n" +
        "    float sd = sdRoundedRect(centeredCoord, halfSize, radius);" + "\n" +
        "    if (-sd >= refractionHeight) {" + "\n" +
        "        return content.eval(coord);" + "\n" +
        "    }" + "\n" +
        "    sd = min(sd, 0.0);" + "\n" +
        "    " + "\n" +
        "    float d = circleMap(1.0 - -sd / refractionHeight) * refractionAmount;" + "\n" +
        "    float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));" + "\n" +
        "    float2 grad = normalize(gradSdRoundedRect(centeredCoord, halfSize, gradRadius) + depthEffect * normalize(centeredCoord));" + "\n" +
        "    " + "\n" +
        "    float2 refractedCoord = coord + d * grad;" + "\n" +
        "    return content.eval(refractedCoord);" + "\n" +
        "}";

    // Real-time masked glass: blurs and refracts the live View content inside the
    // capsule only; the rest of the screen is passed through untouched.
    // Real-time masked glass: blurs and refracts the live View content inside the
    // capsule only; the rest of the screen is passed through untouched.
    // Real-time masked glass: blurs and refracts the live View content inside the
    // capsule only; the rest of the screen is passed through untouched.
    // Real-time masked glass: blurs and refracts the live View content inside the
    // capsule only; the rest of the screen is passed through untouched.
    static final String REALTIME =
        "uniform shader content;" + "\n" +
        "uniform float2 size;" + "\n" +
        "uniform float4 capsule;" + "\n" +
        "uniform float radius;" + "\n" +
        "uniform float blurRadius;" + "\n" +
        "uniform float refractionHeight;" + "\n" +
        "uniform float refractionAmount;" + "\n" +
        "uniform float saturation;" + "\n" +
        "" + "\n" +
        "float sdRoundedBox(float2 p, float2 halfSize, float r) {" + "\n" +
        "    float2 q = abs(p) - halfSize + r;" + "\n" +
        "    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;" + "\n" +
        "}" + "\n" +
        "" + "\n" +
        "float2 gradSdRoundedBox(float2 p, float2 halfSize, float r) {" + "\n" +
        "    float2 q = abs(p) - halfSize + r;" + "\n" +
        "    if (q.x >= 0.0 || q.y >= 0.0) {" + "\n" +
        "        return sign(p) * normalize(max(q, 0.0) + float2(1e-5));" + "\n" +
        "    }" + "\n" +
        "    float gradX = step(q.y, q.x);" + "\n" +
        "    return sign(p) * float2(gradX, 1.0 - gradX);" + "\n" +
        "}" + "\n" +
        "" + "\n" +
        "float circleMap(float x) {" + "\n" +
        "    return 1.0 - sqrt(1.0 - x * x);" + "\n" +
        "}" + "\n" +
        "" + "\n" +
        "half4 main(float2 coord) {" + "\n" +
        "    float2 capCenter = capsule.xy + capsule.zw * 0.5;" + "\n" +
        "    float2 halfSize = capsule.zw * 0.5;" + "\n" +
        "    float2 p = coord - capCenter;" + "\n" +
        "    float sd = sdRoundedBox(p, halfSize, radius);" + "\n" +
        "    if (sd > 0.0) {" + "\n" +
        "        return content.eval(coord);" + "\n" +
        "    }" + "\n" +
        "" + "\n" +
        "    float2 sampleCoord = coord;" + "\n" +
        "    if (sd > -refractionHeight) {" + "\n" +
        "        float s = min(sd, 0.0);" + "\n" +
        "        float d = circleMap(1.0 - -s / refractionHeight) * refractionAmount;" + "\n" +
        "        float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));" + "\n" +
        "        float2 grad = normalize(gradSdRoundedBox(p, halfSize, gradRadius) + float2(1e-5));" + "\n" +
        "        sampleCoord = coord + d * grad;" + "\n" +
        "    }" + "\n" +
        "" + "\n" +
        "    float2 base = clamp(sampleCoord, float2(0.0), size);" + "\n" +
        "    float R = blurRadius;" + "\n" +
        "    // 7x7 gaussian grid (step R/3, sigma ~ R/2): dense enough to avoid ghost copies" + "\n" +
        "    half4 col = content.eval(base) * 0.07327;" + "\n" +
        "    col += content.eval(clamp(base + float2(-3.0, -3.0) * (R / 3.0), float2(0.0), size)) * 0.00134;" + "\n" +
        "    col += content.eval(clamp(base + float2(-3.0, -2.0) * (R / 3.0), float2(0.0), size)) * 0.00408;" + "\n" +
        "    col += content.eval(clamp(base + float2(-3.0, -1.0) * (R / 3.0), float2(0.0), size)) * 0.00794;" + "\n" +
        "    col += content.eval(clamp(base + float2(-3.0, 0.0) * (R / 3.0), float2(0.0), size)) * 0.00992;" + "\n" +
        "    col += content.eval(clamp(base + float2(-3.0, 1.0) * (R / 3.0), float2(0.0), size)) * 0.00794;" + "\n" +
        "    col += content.eval(clamp(base + float2(-3.0, 2.0) * (R / 3.0), float2(0.0), size)) * 0.00408;" + "\n" +
        "    col += content.eval(clamp(base + float2(-3.0, 3.0) * (R / 3.0), float2(0.0), size)) * 0.00134;" + "\n" +
        "    col += content.eval(clamp(base + float2(-2.0, -3.0) * (R / 3.0), float2(0.0), size)) * 0.00408;" + "\n" +
        "    col += content.eval(clamp(base + float2(-2.0, -2.0) * (R / 3.0), float2(0.0), size)) * 0.01238;" + "\n" +
        "    col += content.eval(clamp(base + float2(-2.0, -1.0) * (R / 3.0), float2(0.0), size)) * 0.02412;" + "\n" +
        "    col += content.eval(clamp(base + float2(-2.0, 0.0) * (R / 3.0), float2(0.0), size)) * 0.03012;" + "\n" +
        "    col += content.eval(clamp(base + float2(-2.0, 1.0) * (R / 3.0), float2(0.0), size)) * 0.02412;" + "\n" +
        "    col += content.eval(clamp(base + float2(-2.0, 2.0) * (R / 3.0), float2(0.0), size)) * 0.01238;" + "\n" +
        "    col += content.eval(clamp(base + float2(-2.0, 3.0) * (R / 3.0), float2(0.0), size)) * 0.00408;" + "\n" +
        "    col += content.eval(clamp(base + float2(-1.0, -3.0) * (R / 3.0), float2(0.0), size)) * 0.00794;" + "\n" +
        "    col += content.eval(clamp(base + float2(-1.0, -2.0) * (R / 3.0), float2(0.0), size)) * 0.02412;" + "\n" +
        "    col += content.eval(clamp(base + float2(-1.0, -1.0) * (R / 3.0), float2(0.0), size)) * 0.04698;" + "\n" +
        "    col += content.eval(clamp(base + float2(-1.0, 0.0) * (R / 3.0), float2(0.0), size)) * 0.05867;" + "\n" +
        "    col += content.eval(clamp(base + float2(-1.0, 1.0) * (R / 3.0), float2(0.0), size)) * 0.04698;" + "\n" +
        "    col += content.eval(clamp(base + float2(-1.0, 2.0) * (R / 3.0), float2(0.0), size)) * 0.02412;" + "\n" +
        "    col += content.eval(clamp(base + float2(-1.0, 3.0) * (R / 3.0), float2(0.0), size)) * 0.00794;" + "\n" +
        "    col += content.eval(clamp(base + float2(0.0, -3.0) * (R / 3.0), float2(0.0), size)) * 0.00992;" + "\n" +
        "    col += content.eval(clamp(base + float2(0.0, -2.0) * (R / 3.0), float2(0.0), size)) * 0.03012;" + "\n" +
        "    col += content.eval(clamp(base + float2(0.0, -1.0) * (R / 3.0), float2(0.0), size)) * 0.05867;" + "\n" +
        "    col += content.eval(clamp(base + float2(0.0, 1.0) * (R / 3.0), float2(0.0), size)) * 0.05867;" + "\n" +
        "    col += content.eval(clamp(base + float2(0.0, 2.0) * (R / 3.0), float2(0.0), size)) * 0.03012;" + "\n" +
        "    col += content.eval(clamp(base + float2(0.0, 3.0) * (R / 3.0), float2(0.0), size)) * 0.00992;" + "\n" +
        "    col += content.eval(clamp(base + float2(1.0, -3.0) * (R / 3.0), float2(0.0), size)) * 0.00794;" + "\n" +
        "    col += content.eval(clamp(base + float2(1.0, -2.0) * (R / 3.0), float2(0.0), size)) * 0.02412;" + "\n" +
        "    col += content.eval(clamp(base + float2(1.0, -1.0) * (R / 3.0), float2(0.0), size)) * 0.04698;" + "\n" +
        "    col += content.eval(clamp(base + float2(1.0, 0.0) * (R / 3.0), float2(0.0), size)) * 0.05867;" + "\n" +
        "    col += content.eval(clamp(base + float2(1.0, 1.0) * (R / 3.0), float2(0.0), size)) * 0.04698;" + "\n" +
        "    col += content.eval(clamp(base + float2(1.0, 2.0) * (R / 3.0), float2(0.0), size)) * 0.02412;" + "\n" +
        "    col += content.eval(clamp(base + float2(1.0, 3.0) * (R / 3.0), float2(0.0), size)) * 0.00794;" + "\n" +
        "    col += content.eval(clamp(base + float2(2.0, -3.0) * (R / 3.0), float2(0.0), size)) * 0.00408;" + "\n" +
        "    col += content.eval(clamp(base + float2(2.0, -2.0) * (R / 3.0), float2(0.0), size)) * 0.01238;" + "\n" +
        "    col += content.eval(clamp(base + float2(2.0, -1.0) * (R / 3.0), float2(0.0), size)) * 0.02412;" + "\n" +
        "    col += content.eval(clamp(base + float2(2.0, 0.0) * (R / 3.0), float2(0.0), size)) * 0.03012;" + "\n" +
        "    col += content.eval(clamp(base + float2(2.0, 1.0) * (R / 3.0), float2(0.0), size)) * 0.02412;" + "\n" +
        "    col += content.eval(clamp(base + float2(2.0, 2.0) * (R / 3.0), float2(0.0), size)) * 0.01238;" + "\n" +
        "    col += content.eval(clamp(base + float2(2.0, 3.0) * (R / 3.0), float2(0.0), size)) * 0.00408;" + "\n" +
        "    col += content.eval(clamp(base + float2(3.0, -3.0) * (R / 3.0), float2(0.0), size)) * 0.00134;" + "\n" +
        "    col += content.eval(clamp(base + float2(3.0, -2.0) * (R / 3.0), float2(0.0), size)) * 0.00408;" + "\n" +
        "    col += content.eval(clamp(base + float2(3.0, -1.0) * (R / 3.0), float2(0.0), size)) * 0.00794;" + "\n" +
        "    col += content.eval(clamp(base + float2(3.0, 0.0) * (R / 3.0), float2(0.0), size)) * 0.00992;" + "\n" +
        "    col += content.eval(clamp(base + float2(3.0, 1.0) * (R / 3.0), float2(0.0), size)) * 0.00794;" + "\n" +
        "    col += content.eval(clamp(base + float2(3.0, 2.0) * (R / 3.0), float2(0.0), size)) * 0.00408;" + "\n" +
        "    col += content.eval(clamp(base + float2(3.0, 3.0) * (R / 3.0), float2(0.0), size)) * 0.00134;" + "\n" +
        "" + "\n" +
        "    float luma = dot(col.rgb, float3(0.2126, 0.7152, 0.0722));" + "\n" +
        "    col.rgb = mix(float3(luma), col.rgb, saturation);" + "\n" +
        "    col.a = 1.0;" + "\n" +
        "    return col;" + "\n" +
        "}";

    // Metaball/gooey threshold shader for the sticky lens trail.
    static final String GOO =
        "uniform shader content;" + "\n" +
        "uniform float threshold;" + "\n" +
        "uniform float softness;" + "\n" +
        "layout(color) uniform half4 color;" + "\n" +
        "half4 main(float2 coord) {" + "\n" +
        "    half4 c = content.eval(coord);" + "\n" +
        "    float a = smoothstep(threshold - softness, threshold + softness, c.a);" + "\n" +
        "    return half4(color.rgb, color.a * a);" + "\n" +
        "}";

    // RoundedRectRefractionWithDispersionShaderString
    static final String DISPERSION =
        "uniform shader content;" + "\n" +
        "" + "\n" +
        "uniform float2 size;" + "\n" +
        "uniform float2 offset;" + "\n" +
        "uniform float4 cornerRadii;" + "\n" +
        "uniform float refractionHeight;" + "\n" +
        "uniform float refractionAmount;" + "\n" +
        "uniform float depthEffect;" + "\n" +
        "uniform float chromaticAberration;" + "\n" +
        "" + "\n" +
        "float radiusAt(float2 coord, float4 radii) {" + "\n" +
        "    if (coord.x >= 0.0) {" + "\n" +
        "        if (coord.y <= 0.0) return radii.y;" + "\n" +
        "        else return radii.z;" + "\n" +
        "    } else {" + "\n" +
        "        if (coord.y <= 0.0) return radii.x;" + "\n" +
        "        else return radii.w;" + "\n" +
        "    }" + "\n" +
        "}" + "\n" +
        "" + "\n" +
        "float sdRoundedRect(float2 coord, float2 halfSize, float radius) {" + "\n" +
        "    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));" + "\n" +
        "    float outside = length(max(cornerCoord, 0.0)) - radius;" + "\n" +
        "    float inside = min(max(cornerCoord.x, cornerCoord.y), 0.0);" + "\n" +
        "    return outside + inside;" + "\n" +
        "}" + "\n" +
        "" + "\n" +
        "float2 gradSdRoundedRect(float2 coord, float2 halfSize, float radius) {" + "\n" +
        "    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));" + "\n" +
        "    if (cornerCoord.x >= 0.0 || cornerCoord.y >= 0.0) {" + "\n" +
        "        return sign(coord) * normalize(max(cornerCoord, 0.0));" + "\n" +
        "    } else {" + "\n" +
        "        float gradX = step(cornerCoord.y, cornerCoord.x);" + "\n" +
        "        return sign(coord) * float2(gradX, 1.0 - gradX);" + "\n" +
        "    }" + "\n" +
        "}" + "\n" +
        "" + "\n" +
        "float circleMap(float x) {" + "\n" +
        "    return 1.0 - sqrt(1.0 - x * x);" + "\n" +
        "}" + "\n" +
        "" + "\n" +
        "half4 main(float2 coord) {" + "\n" +
        "    float2 halfSize = size * 0.5;" + "\n" +
        "    float2 centeredCoord = (coord + offset) - halfSize;" + "\n" +
        "    float radius = radiusAt(coord, cornerRadii);" + "\n" +
        "    " + "\n" +
        "    float sd = sdRoundedRect(centeredCoord, halfSize, radius);" + "\n" +
        "    if (-sd >= refractionHeight) {" + "\n" +
        "        return content.eval(coord);" + "\n" +
        "    }" + "\n" +
        "    sd = min(sd, 0.0);" + "\n" +
        "    " + "\n" +
        "    float d = circleMap(1.0 - -sd / refractionHeight) * refractionAmount;" + "\n" +
        "    float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));" + "\n" +
        "    float2 grad = normalize(gradSdRoundedRect(centeredCoord, halfSize, gradRadius) + depthEffect * normalize(centeredCoord));" + "\n" +
        "    " + "\n" +
        "    float2 refractedCoord = coord + d * grad;" + "\n" +
        "    float dispersionIntensity = chromaticAberration * ((centeredCoord.x * centeredCoord.y) / (halfSize.x * halfSize.y));" + "\n" +
        "    float2 dispersedCoord = d * grad * dispersionIntensity;" + "\n" +
        "    " + "\n" +
        "    half4 color = half4(0.0);" + "\n" +
        "    " + "\n" +
        "    half4 red = content.eval(refractedCoord + dispersedCoord);" + "\n" +
        "    color.r += red.r / 3.5;" + "\n" +
        "    color.a += red.a / 7.0;" + "\n" +
        "    " + "\n" +
        "    half4 orange = content.eval(refractedCoord + dispersedCoord * (2.0 / 3.0));" + "\n" +
        "    color.r += orange.r / 3.5;" + "\n" +
        "    color.g += orange.g / 7.0;" + "\n" +
        "    color.a += orange.a / 7.0;" + "\n" +
        "    " + "\n" +
        "    half4 yellow = content.eval(refractedCoord + dispersedCoord * (1.0 / 3.0));" + "\n" +
        "    color.r += yellow.r / 3.5;" + "\n" +
        "    color.g += yellow.g / 3.5;" + "\n" +
        "    color.a += yellow.a / 7.0;" + "\n" +
        "    " + "\n" +
        "    half4 green = content.eval(refractedCoord);" + "\n" +
        "    color.g += green.g / 3.5;" + "\n" +
        "    color.a += green.a / 7.0;" + "\n" +
        "    " + "\n" +
        "    half4 cyan = content.eval(refractedCoord - dispersedCoord * (1.0 / 3.0));" + "\n" +
        "    color.g += cyan.g / 3.5;" + "\n" +
        "    color.b += cyan.b / 3.0;" + "\n" +
        "    color.a += cyan.a / 7.0;" + "\n" +
        "    " + "\n" +
        "    half4 blue = content.eval(refractedCoord - dispersedCoord * (2.0 / 3.0));" + "\n" +
        "    color.b += blue.b / 3.0;" + "\n" +
        "    color.a += blue.a / 7.0;" + "\n" +
        "    " + "\n" +
        "    half4 purple = content.eval(refractedCoord - dispersedCoord);" + "\n" +
        "    color.r += purple.r / 7.0;" + "\n" +
        "    color.b += purple.b / 3.0;" + "\n" +
        "    color.a += purple.a / 7.0;" + "\n" +
        "    " + "\n" +
        "    return color;" + "\n" +
        "}";
}
