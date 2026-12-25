package net.pochi.pochimod.geo.climate;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

import java.util.Arrays;
import java.util.stream.IntStream;

/**
 * The biome parameters with the same spread as in vanilla (landforms key vanilla_biome_shares, new worlds;
 * docs/landforms/biome_shares.md). Vanilla's five multi-noise values are separate noises, all but unrelated to each
 * other (correlation under 0.02), so the share of each biome comes from their spread alone. Here every value is our
 * own quantity put through its rank onto vanilla's spread:
 *
 *   continents (inland)  the crust                     (thick crust: far inland)
 *   erosion              how mountainous               (mountains: low erosion); rough hills in patches: band E5;
 *                        wetlands stay in E6 (GeoWorld); on the coast, how steeply the land rises (cliffs: stony shore)
 *   weirdness            a noise of its own, apart from the height (vanilla's peaks and valleys are also apart
 *                        from the erosion); never in the valley band, which only rivers get
 *   temperature          our warmth and the vanilla noise, mixed as normal scores so the mix keeps vanilla's spread
 *   vegetation           our dryness (reversed) and the vanilla noise, the same way
 *
 * Our quantities are related (thick crust under mountains, colder high up), which vanilla's values are not; so on land
 * each one, as a normal score, has the part that follows the ones before it taken out (in the order mountain, crust,
 * warmth, dryness), with the correlations measured once per world. The sea's temperature has its own spread.
 *
 * The tables are vanilla 26.4's, measured over seeds 777, 12345, 19980907 and 42 (48000 blocks square, every 200):
 * quantiles at 0, 0.5, 1 .. 100 % (finer steps matter at the ends: the
 * lowest erosion, the peaks, is only 0.6 % of vanilla's). Our own spreads are measured once per world, round the origin.
 */
public final class VanillaShares {
    /** Vanilla temperature and vegetation noise, everywhere. */
    static final double[] T_ALL = {
            -1.3185, -0.9151, -0.8476, -0.8002, -0.7600, -0.7279, -0.6993, -0.6723, -0.6490, -0.6273, -0.6073, -0.5888, -0.5728,
            -0.5573, -0.5430, -0.5299, -0.5171, -0.5049, -0.4930, -0.4820, -0.4712, -0.4606, -0.4507, -0.4406, -0.4311, -0.4215,
            -0.4129, -0.4038, -0.3953, -0.3871, -0.3790, -0.3708, -0.3633, -0.3555, -0.3479, -0.3408, -0.3343, -0.3274, -0.3203,
            -0.3135, -0.3067, -0.3002, -0.2937, -0.2874, -0.2813, -0.2752, -0.2694, -0.2632, -0.2574, -0.2514, -0.2456, -0.2398,
            -0.2342, -0.2288, -0.2232, -0.2175, -0.2119, -0.2064, -0.2013, -0.1961, -0.1907, -0.1855, -0.1802, -0.1749, -0.1695,
            -0.1642, -0.1591, -0.1541, -0.1491, -0.1440, -0.1390, -0.1339, -0.1290, -0.1239, -0.1191, -0.1142, -0.1094, -0.1048,
            -0.1000, -0.0949, -0.0900, -0.0852, -0.0803, -0.0755, -0.0708, -0.0660, -0.0615, -0.0569, -0.0520, -0.0472, -0.0425,
            -0.0377, -0.0330, -0.0281, -0.0233, -0.0185, -0.0140, -0.0094, -0.0048, 0.0000, 0.0046, 0.0090, 0.0137, 0.0181,
            0.0229, 0.0279, 0.0325, 0.0373, 0.0421, 0.0466, 0.0512, 0.0558, 0.0602, 0.0650, 0.0697, 0.0741, 0.0789, 0.0835,
            0.0881, 0.0927, 0.0975, 0.1024, 0.1072, 0.1119, 0.1167, 0.1214, 0.1262, 0.1309, 0.1359, 0.1405, 0.1454, 0.1504,
            0.1554, 0.1602, 0.1652, 0.1700, 0.1750, 0.1800, 0.1848, 0.1901, 0.1951, 0.2002, 0.2056, 0.2110, 0.2162, 0.2216,
            0.2269, 0.2324, 0.2381, 0.2438, 0.2493, 0.2549, 0.2607, 0.2667, 0.2723, 0.2782, 0.2840, 0.2901, 0.2962, 0.3026,
            0.3094, 0.3158, 0.3225, 0.3290, 0.3355, 0.3422, 0.3491, 0.3563, 0.3636, 0.3709, 0.3782, 0.3855, 0.3932, 0.4010,
            0.4089, 0.4172, 0.4262, 0.4354, 0.4447, 0.4542, 0.4640, 0.4743, 0.4853, 0.4965, 0.5075, 0.5198, 0.5322, 0.5457,
            0.5597, 0.5745, 0.5902, 0.6068, 0.6242, 0.6438, 0.6659, 0.6889, 0.7168, 0.7519, 0.7952, 0.8727, 1.2674};
    static final double[] H_ALL = {
            -1.0172, -0.6018, -0.5475, -0.5139, -0.4880, -0.4669, -0.4487, -0.4336, -0.4206, -0.4085, -0.3968, -0.3859, -0.3759,
            -0.3668, -0.3576, -0.3490, -0.3411, -0.3340, -0.3264, -0.3192, -0.3124, -0.3055, -0.2990, -0.2925, -0.2864, -0.2805,
            -0.2746, -0.2689, -0.2635, -0.2582, -0.2530, -0.2480, -0.2430, -0.2380, -0.2333, -0.2286, -0.2239, -0.2192, -0.2147,
            -0.2105, -0.2061, -0.2018, -0.1974, -0.1931, -0.1890, -0.1850, -0.1811, -0.1772, -0.1731, -0.1692, -0.1654, -0.1615,
            -0.1578, -0.1540, -0.1501, -0.1465, -0.1428, -0.1393, -0.1360, -0.1324, -0.1287, -0.1253, -0.1220, -0.1185, -0.1151,
            -0.1116, -0.1083, -0.1049, -0.1015, -0.0983, -0.0950, -0.0916, -0.0884, -0.0851, -0.0817, -0.0786, -0.0754, -0.0722,
            -0.0692, -0.0660, -0.0625, -0.0594, -0.0562, -0.0532, -0.0499, -0.0468, -0.0437, -0.0404, -0.0374, -0.0342, -0.0311,
            -0.0281, -0.0249, -0.0218, -0.0187, -0.0156, -0.0124, -0.0094, -0.0062, -0.0031, 0.0000, 0.0030, 0.0061, 0.0094,
            0.0124, 0.0155, 0.0186, 0.0216, 0.0246, 0.0276, 0.0308, 0.0338, 0.0371, 0.0403, 0.0433, 0.0464, 0.0496, 0.0527,
            0.0557, 0.0591, 0.0622, 0.0656, 0.0690, 0.0722, 0.0754, 0.0785, 0.0817, 0.0850, 0.0883, 0.0917, 0.0948, 0.0981,
            0.1013, 0.1047, 0.1079, 0.1112, 0.1146, 0.1181, 0.1215, 0.1247, 0.1282, 0.1318, 0.1355, 0.1392, 0.1428, 0.1465,
            0.1500, 0.1537, 0.1576, 0.1614, 0.1655, 0.1693, 0.1733, 0.1773, 0.1814, 0.1854, 0.1895, 0.1936, 0.1978, 0.2020,
            0.2065, 0.2108, 0.2153, 0.2201, 0.2248, 0.2295, 0.2342, 0.2389, 0.2439, 0.2488, 0.2539, 0.2591, 0.2644, 0.2698,
            0.2756, 0.2814, 0.2875, 0.2936, 0.2999, 0.3065, 0.3133, 0.3204, 0.3274, 0.3348, 0.3427, 0.3513, 0.3597, 0.3692,
            0.3784, 0.3887, 0.3997, 0.4120, 0.4250, 0.4395, 0.4550, 0.4730, 0.4944, 0.5208, 0.5562, 0.6132, 0.9605};
    /** Vanilla continentalness inland (from -0.11). */
    static final double[] C_INLAND = {
            -0.1100, -0.1071, -0.1042, -0.1014, -0.0985, -0.0954, -0.0923, -0.0892, -0.0863, -0.0833, -0.0805, -0.0775, -0.0746,
            -0.0718, -0.0689, -0.0658, -0.0629, -0.0599, -0.0570, -0.0540, -0.0510, -0.0480, -0.0450, -0.0419, -0.0389, -0.0358,
            -0.0330, -0.0300, -0.0271, -0.0244, -0.0215, -0.0186, -0.0158, -0.0128, -0.0098, -0.0069, -0.0041, -0.0011, 0.0017,
            0.0047, 0.0075, 0.0103, 0.0133, 0.0160, 0.0187, 0.0216, 0.0243, 0.0272, 0.0300, 0.0330, 0.0358, 0.0388, 0.0417,
            0.0445, 0.0473, 0.0504, 0.0530, 0.0559, 0.0588, 0.0616, 0.0649, 0.0678, 0.0707, 0.0735, 0.0764, 0.0793, 0.0822,
            0.0850, 0.0878, 0.0906, 0.0934, 0.0964, 0.0996, 0.1028, 0.1058, 0.1087, 0.1120, 0.1150, 0.1182, 0.1212, 0.1243,
            0.1272, 0.1301, 0.1332, 0.1362, 0.1393, 0.1422, 0.1455, 0.1485, 0.1516, 0.1546, 0.1577, 0.1608, 0.1640, 0.1672,
            0.1706, 0.1739, 0.1770, 0.1804, 0.1836, 0.1867, 0.1900, 0.1932, 0.1964, 0.1998, 0.2030, 0.2064, 0.2096, 0.2131,
            0.2165, 0.2199, 0.2232, 0.2264, 0.2297, 0.2331, 0.2366, 0.2400, 0.2435, 0.2469, 0.2506, 0.2543, 0.2576, 0.2611,
            0.2649, 0.2686, 0.2724, 0.2759, 0.2798, 0.2837, 0.2875, 0.2914, 0.2952, 0.2992, 0.3032, 0.3074, 0.3112, 0.3152,
            0.3190, 0.3232, 0.3272, 0.3315, 0.3356, 0.3398, 0.3441, 0.3486, 0.3527, 0.3570, 0.3615, 0.3660, 0.3710, 0.3754,
            0.3802, 0.3848, 0.3899, 0.3947, 0.3995, 0.4048, 0.4100, 0.4154, 0.4207, 0.4260, 0.4317, 0.4371, 0.4431, 0.4481,
            0.4540, 0.4600, 0.4661, 0.4722, 0.4785, 0.4851, 0.4918, 0.4987, 0.5057, 0.5133, 0.5206, 0.5285, 0.5365, 0.5449,
            0.5538, 0.5629, 0.5720, 0.5815, 0.5917, 0.6023, 0.6136, 0.6256, 0.6377, 0.6503, 0.6645, 0.6789, 0.6949, 0.7120,
            0.7319, 0.7539, 0.7808, 0.8108, 0.8480, 0.8976, 0.9726, 1.3672};
    /** Vanilla erosion, everywhere. */
    static final double[] E_ALL = {
            -1.4048, -0.7923, -0.7170, -0.6713, -0.6374, -0.6085, -0.5832, -0.5638, -0.5451, -0.5286, -0.5127, -0.4987, -0.4854,
            -0.4727, -0.4612, -0.4502, -0.4403, -0.4301, -0.4202, -0.4109, -0.4022, -0.3935, -0.3849, -0.3769, -0.3684, -0.3608,
            -0.3536, -0.3462, -0.3391, -0.3324, -0.3254, -0.3189, -0.3124, -0.3059, -0.2998, -0.2938, -0.2879, -0.2821, -0.2764,
            -0.2704, -0.2645, -0.2588, -0.2534, -0.2479, -0.2427, -0.2375, -0.2323, -0.2271, -0.2221, -0.2171, -0.2122, -0.2073,
            -0.2025, -0.1977, -0.1929, -0.1881, -0.1835, -0.1790, -0.1744, -0.1697, -0.1652, -0.1608, -0.1563, -0.1519, -0.1473,
            -0.1431, -0.1386, -0.1343, -0.1300, -0.1257, -0.1216, -0.1173, -0.1131, -0.1087, -0.1044, -0.1003, -0.0961, -0.0920,
            -0.0880, -0.0839, -0.0801, -0.0760, -0.0718, -0.0678, -0.0639, -0.0600, -0.0560, -0.0522, -0.0481, -0.0442, -0.0403,
            -0.0364, -0.0325, -0.0287, -0.0248, -0.0208, -0.0168, -0.0129, -0.0089, -0.0050, -0.0011, 0.0028, 0.0064, 0.0105,
            0.0145, 0.0185, 0.0223, 0.0261, 0.0300, 0.0340, 0.0380, 0.0419, 0.0458, 0.0499, 0.0538, 0.0578, 0.0618, 0.0659,
            0.0698, 0.0738, 0.0780, 0.0821, 0.0861, 0.0901, 0.0940, 0.0982, 0.1023, 0.1067, 0.1109, 0.1153, 0.1194, 0.1238,
            0.1282, 0.1323, 0.1368, 0.1412, 0.1457, 0.1501, 0.1544, 0.1589, 0.1634, 0.1680, 0.1724, 0.1768, 0.1814, 0.1862,
            0.1907, 0.1954, 0.2004, 0.2054, 0.2104, 0.2152, 0.2204, 0.2253, 0.2304, 0.2352, 0.2405, 0.2456, 0.2511, 0.2566,
            0.2621, 0.2680, 0.2733, 0.2788, 0.2846, 0.2906, 0.2966, 0.3027, 0.3087, 0.3154, 0.3218, 0.3282, 0.3349, 0.3417,
            0.3486, 0.3563, 0.3634, 0.3710, 0.3791, 0.3875, 0.3961, 0.4044, 0.4137, 0.4228, 0.4327, 0.4433, 0.4538, 0.4653,
            0.4775, 0.4900, 0.5030, 0.5169, 0.5328, 0.5511, 0.5724, 0.5955, 0.6235, 0.6576, 0.7035, 0.7778, 1.2986};
    /** Vanilla |weirdness| outside the valley band (|w| < 0.05, the rivers). */
    static final double[] W_ABS = {
            0.0500, 0.0519, 0.0538, 0.0558, 0.0579, 0.0599, 0.0619, 0.0638, 0.0658, 0.0677, 0.0698, 0.0718, 0.0738, 0.0757,
            0.0778, 0.0799, 0.0820, 0.0840, 0.0860, 0.0880, 0.0900, 0.0920, 0.0941, 0.0961, 0.0981, 0.1001, 0.1021, 0.1042,
            0.1061, 0.1082, 0.1103, 0.1124, 0.1145, 0.1166, 0.1186, 0.1207, 0.1227, 0.1249, 0.1270, 0.1290, 0.1311, 0.1332,
            0.1353, 0.1374, 0.1396, 0.1417, 0.1440, 0.1461, 0.1482, 0.1504, 0.1525, 0.1546, 0.1569, 0.1590, 0.1612, 0.1635,
            0.1657, 0.1679, 0.1700, 0.1723, 0.1746, 0.1768, 0.1790, 0.1812, 0.1834, 0.1857, 0.1879, 0.1902, 0.1924, 0.1946,
            0.1969, 0.1991, 0.2013, 0.2038, 0.2061, 0.2085, 0.2109, 0.2132, 0.2155, 0.2178, 0.2201, 0.2225, 0.2249, 0.2274,
            0.2300, 0.2325, 0.2348, 0.2374, 0.2399, 0.2425, 0.2450, 0.2475, 0.2499, 0.2526, 0.2552, 0.2579, 0.2604, 0.2628,
            0.2654, 0.2679, 0.2705, 0.2731, 0.2757, 0.2784, 0.2810, 0.2836, 0.2863, 0.2891, 0.2917, 0.2944, 0.2972, 0.3001,
            0.3029, 0.3057, 0.3085, 0.3114, 0.3143, 0.3173, 0.3202, 0.3231, 0.3260, 0.3289, 0.3319, 0.3349, 0.3379, 0.3410,
            0.3442, 0.3472, 0.3503, 0.3536, 0.3569, 0.3601, 0.3633, 0.3664, 0.3698, 0.3732, 0.3767, 0.3800, 0.3834, 0.3870,
            0.3908, 0.3946, 0.3981, 0.4019, 0.4056, 0.4093, 0.4130, 0.4169, 0.4207, 0.4248, 0.4290, 0.4329, 0.4372, 0.4413,
            0.4455, 0.4500, 0.4546, 0.4589, 0.4638, 0.4686, 0.4733, 0.4783, 0.4834, 0.4881, 0.4932, 0.4983, 0.5036, 0.5091,
            0.5146, 0.5205, 0.5263, 0.5323, 0.5384, 0.5444, 0.5507, 0.5572, 0.5640, 0.5715, 0.5786, 0.5858, 0.5938, 0.6020,
            0.6106, 0.6196, 0.6287, 0.6385, 0.6490, 0.6603, 0.6720, 0.6841, 0.6977, 0.7110, 0.7262, 0.7444, 0.7646, 0.7878,
            0.8146, 0.8470, 0.8910, 0.9664, 1.5184};
    /** Vanilla's share of erosion below 0.45 (bands E0 .. E4) and in E5 (0.45 .. 0.55). E6 (0.0353) is the wetlands'. */
    static final double BELOW_E5 = 0.9282, E5 = 0.0365;
    /** Erosion in band E5 for the rough hills, and the share of mid-mountainous ground they are picked from. */
    static final double E5_VALUE = 0.5, E5_FROM = 0.25, E5_TO = 0.85;
    /** Share of the land the rough hills are picked on: a little under E5, since inland has more mid-mountainous ground. */
    static final double E5_PICK = 0.031;
    /** How strongly our climate leads the biome climate (as in ClimateBiomes). */
    public static final double RHO = 0.8;
    private static final double REST = Math.sqrt(1 - RHO * RHO);
    /** The noises of the weirdness and of the rough-hill patches (blocks, as the terrain is worked out). */
    static final double W_SCALE = 900, E5_SCALE = 700;
    private static final long W_SALT = 0x5745495244L, E5_SALT = 0x524F554748L;

    private static final double HALF = 24000, STEP = 800;

    private final long seed;
    private final double sea, relief;
    private final float[] crust, mount, warmth, aridity, wNoise, e5Noise, seaWarmth;
    /** The spreads of the scores once the parts that follow the others are taken out (they are not quite normal). */
    private float[] cRes, wRes, aRes;
    /** Crust, warmth and dryness sorted within bands of how mountainous the ground is (conditional ranks). */
    private float[][] crustBy, warmthBy, aridityBy;
    /** Bands of the mountain rank for the conditional ranks. */
    static final int BANDS = 8;
    /** Gram-Schmidt on the normal scores: crust on mountain; warmth on mountain, crust; dryness on all three. */
    private final double cM, cS, wM, wC, wS, aM, aC, aW, aS;

    private VanillaShares(long seed, double sea, double relief, float[] crust, float[] mount, float[] warmth, float[] aridity,
                          float[] wNoise, float[] e5Noise, float[] seaWarmth, double[] g) {
        this.seed = seed; this.sea = sea; this.relief = relief;
        this.crust = crust; this.mount = mount; this.warmth = warmth; this.aridity = aridity; this.wNoise = wNoise; this.e5Noise = e5Noise;
        this.seaWarmth = seaWarmth;
        cM = g[0]; cS = g[1]; wM = g[2]; wC = g[3]; wS = g[4]; aM = g[5]; aC = g[6]; aW = g[7]; aS = g[8];
    }

    /** Measures this world's own spreads round the origin, inland and at sea (the same every time for the same world). */
    public static VanillaShares of(long seed, HeightSource ground, ClimateField climate, double sea, double relief) {
        int n = (int) (2 * HALF / STEP) + 1;
        double[][] v = new double[n * n][];
        boolean[] land = new boolean[n * n], wet = new boolean[n * n];
        IntStream.range(0, n * n).parallel().forEach(p -> {
            double x = -HALF + (p % n) * STEP, z = -HALF + (p / n) * STEP;
            GeoSample s = ground.sample(x, z);
            double[] c = climate.point(x, z);
            wet[p] = s.y() <= sea;
            // inland only: low ground on thin crust is the coast (GeoWorld.continents), which has values of its own
            land[p] = !wet[p] && Math.max(-0.16 + 1.16 * Noise.smoothstep(0, 0.6, s.crust()),
                    -0.16 + 0.1 * Noise.smoothstep(6, 14, s.y() - sea)) >= -0.11;
            v[p] = new double[]{s.crust(), mountain(s.uplift(), s.y(), sea, relief), c[1], c[0],
                    Noise.fbm(seed ^ W_SALT, x / W_SCALE, z / W_SCALE, 3), Noise.fbm(seed ^ E5_SALT, x / E5_SCALE, z / E5_SCALE, 2)};
        });
        int nl = 0;
        for (boolean b : land) if (b) nl++;
        boolean useAll = nl < 100;                              // hardly any land: measure everywhere
        float[][] cols = new float[6][];
        for (int i = 0; i < 6; i++) {
            float[] a = new float[n * n];
            int k = 0;
            for (int p = 0; p < n * n; p++) if (useAll || land[p]) a[k++] = (float) v[p][i];
            cols[i] = Arrays.copyOf(a, k);
            Arrays.sort(cols[i]);
        }
        // the sea's own warmth (the ocean biomes follow it, and the ice caves under them)
        float[] sw = new float[n * n];
        int ks = 0;
        for (int p = 0; p < n * n; p++) if (wet[p] || useAll) sw[ks++] = (float) v[p][2];
        if (ks < 100) { sw = cols[2].clone(); ks = sw.length; }
        sw = Arrays.copyOf(sw, ks);
        Arrays.sort(sw);
        // crust, warmth and dryness ranked within bands of how mountainous (a relation a straight line misses)
        float[][][] by = new float[3][BANDS][];
        {
            int[] cnt = new int[BANDS];
            float[][][] tmp = new float[3][BANDS][n * n];
            for (int p = 0; p < n * n; p++)
                if (useAll || land[p]) {
                    int b = Math.min(BANDS - 1, (int) (rank(cols[1], v[p][1]) * BANDS));
                    tmp[0][b][cnt[b]] = (float) v[p][0];
                    tmp[1][b][cnt[b]] = (float) v[p][2];
                    tmp[2][b][cnt[b]] = (float) v[p][3];
                    cnt[b]++;
                }
            for (int i = 0; i < 3; i++)
                for (int b = 0; b < BANDS; b++) {
                    by[i][b] = Arrays.copyOf(tmp[i][b], Math.max(1, cnt[b]));
                    if (cnt[b] == 0) by[i][b][0] = cols[i == 0 ? 0 : i + 1][cols[0].length / 2];
                    Arrays.sort(by[i][b]);
                }
        }
        // normal scores on land, and the Gram-Schmidt steps
        int m = cols[0].length;
        double[] zm = new double[m], zc = new double[m], zw = new double[m], za = new double[m];
        int k = 0;
        for (int p = 0; p < n * n; p++)
            if (useAll || land[p]) {
                double mr = rank(cols[1], v[p][1]);
                zm[k] = normal(mr);
                zc[k] = normal(banded(by[0], mr, v[p][0]));
                zw[k] = normal(banded(by[1], mr, v[p][2]));
                za[k] = normal(1 - banded(by[2], mr, v[p][3]));
                k++;
            }
        double[] g = new double[9];
        double[] em = unit(zm);
        g[0] = dot(unit(zc), em);
        double[] c1 = residual(zc, em, g[0]);
        g[1] = Math.sqrt(Math.max(1e-6, 1 - g[0] * g[0]));
        double[] ec = scale(c1, 1 / g[1]);
        double[] uw = unit(zw);
        g[2] = dot(uw, em); g[3] = dot(uw, unit(ec));
        g[4] = Math.sqrt(Math.max(1e-6, 1 - g[2] * g[2] - g[3] * g[3]));
        double[] ew = new double[m];
        for (int i = 0; i < m; i++) ew[i] = (zw[i] - g[2] * zm[i] - g[3] * ec[i]) / g[4];
        double[] ua = unit(za);
        g[5] = dot(ua, em); g[6] = dot(ua, unit(ec)); g[7] = dot(ua, unit(ew));
        g[8] = Math.sqrt(Math.max(1e-6, 1 - g[5] * g[5] - g[6] * g[6] - g[7] * g[7]));
        VanillaShares out = new VanillaShares(seed, sea, relief, cols[0], cols[1], cols[2], cols[3], cols[4], cols[5], sw, g);
        out.crustBy = by[0]; out.warmthBy = by[1]; out.aridityBy = by[2];
        float[][] res = new float[3][m];
        k = 0;
        for (int p = 0; p < n * n; p++)
            if (useAll || land[p]) {
                double[] r = out.residuals(v[p][1], v[p][0], v[p][2], v[p][3]);
                for (int i = 0; i < 3; i++) res[i][k] = (float) r[i];
                k++;
            }
        for (float[] r : res) Arrays.sort(r);
        out.cRes = res[0]; out.wRes = res[1]; out.aRes = res[2];
        return out;
    }

    /** Correlation-style helpers on score vectors (mean about 0, spread about 1). */
    private static double[] unit(double[] a) {
        double mean = 0, ss = 0;
        for (double x : a) mean += x;
        mean /= a.length;
        for (double x : a) ss += (x - mean) * (x - mean);
        double sd = Math.sqrt(ss / a.length);
        double[] u = new double[a.length];
        for (int i = 0; i < a.length; i++) u[i] = (a[i] - mean) / sd;
        return u;
    }

    private static double dot(double[] a, double[] b) {
        double s = 0;
        for (int i = 0; i < a.length; i++) s += a[i] * b[i];
        return s / a.length;
    }

    private static double[] residual(double[] a, double[] e, double b) {
        double[] r = new double[a.length];
        for (int i = 0; i < a.length; i++) r[i] = a[i] - b * e[i];
        return r;
    }

    private static double[] scale(double[] a, double f) {
        double[] r = new double[a.length];
        for (int i = 0; i < a.length; i++) r[i] = a[i] * f;
        return r;
    }

    /**
     * Rank of v among the samples of the bands of mountain rank mr, blended between the two nearest bands so that it
     * changes smoothly across the land.
     */
    private static double banded(float[][] by, double mr, double v) {
        double pos = mr * BANDS - 0.5;
        int b0 = Math.max(0, Math.min(BANDS - 1, (int) Math.floor(pos))), b1 = Math.min(BANDS - 1, b0 + 1);
        double f = Math.max(0, Math.min(1, pos - b0));
        return (1 - f) * rank(by[b0], v) + f * rank(by[b1], v);
    }

    /**
     * Crust, warmth and dryness as normal scores, each ranked within its band of how mountainous and with the part that
     * follows those before it taken out.
     */
    private double[] residuals(double mountain, double crust, double warmth, double aridity) {
        double mr = rank(mount, mountain);
        double zm = normal(mr);
        double zc = (normal(banded(crustBy, mr, crust)) - cM * zm) / cS;
        double zw = (normal(banded(warmthBy, mr, warmth)) - wM * zm - wC * zc) / wS;
        double za = (normal(1 - banded(aridityBy, mr, aridity)) - aM * zm - aC * zc - aW * zw) / aS;
        return new double[]{zc, zw, za};
    }

    /** The residual scores as ranks of their own spread on land: {crust, warmth, dryness}, 0 .. 1. */
    public double[] ranks(double mountain, double crust, double warmth, double aridity) {
        double[] r = residuals(mountain, crust, warmth, aridity);
        return new double[]{rank(cRes, r[0]), rank(wRes, r[1]), rank(aRes, r[2])};
    }

    /** How mountainous: tectonic uplift or height above the sea (as GeoWorld's erosion has it), 0 .. about 1.6. */
    public static double mountain(double uplift, double y, double sea, double relief) {
        double h = Math.max(0, Math.min(1, (y - sea) / relief));
        return Math.max(uplift, h * 1.6);
    }

    /** Continentalness of inland ground (not the coast), from its crust (apart from how mountainous it is). */
    public double continents(double crust, double mountain) {
        return inverse(C_INLAND, ranks(mountain, crust, 0, 0)[0]);
    }

    /**
     * Erosion of inland ground: the more mountainous, the lower; rough hills in patches get band E5. (Wetlands, E6, are
     * set by GeoWorld.)
     */
    public double erosion(double mountain, double x, double z) {
        double r = rank(mount, mountain);
        if (r > E5_FROM && r < E5_TO) {
            double patch = rank(e5Noise, Noise.fbm(seed ^ E5_SALT, x / E5_SCALE, z / E5_SCALE, 2));
            if (patch > 1 - E5_PICK / (E5_TO - E5_FROM)) return E5_VALUE;
        }
        // the rough hills and the wetlands take their ground out of the rest: spread what is left over E0 .. E4
        double u = BELOW_E5 * kept(1 - r) / kept(1 - WETLAND);
        return inverse(E_ALL, Math.min(u, BELOW_E5 - 1e-4));
    }

    /** About the share of inland ground that is wetland (E6, GeoWorld; the flattest). */
    static final double WETLAND = 0.034;

    /** Share of the ground up to mountain rank 1 - s (s from the most mountainous) not taken by the rough hills. */
    private static double kept(double s) {
        double pick = E5_PICK / (E5_TO - E5_FROM);
        double lo = 1 - E5_TO, hi = 1 - E5_FROM;
        return s - pick * Math.max(0, Math.min(s, hi) - lo);
    }

    /**
     * How high the land rises behind the coast (GeoWorld.shoreRise, blocks), quantiles (0, 2.5 .. 100 %) over the coasts
     * of seeds 777, 12345, 19980907 and 42 (the mean of the four seeds' quantiles).
     */
    static final double[] RISE = {
            0.0, 0.4, 0.6, 0.8, 1.0, 1.2, 1.5, 1.9, 2.5, 3.5, 4.2, 5.0, 5.8, 6.4, 7.0, 7.9, 8.6, 9.3, 10.2, 10.9, 11.8, 12.4, 13.4, 14.2, 15.2,
            16.5, 18.0, 19.4, 20.7, 22.7, 25.2, 26.7, 29.7, 33.0, 35.2, 39.0, 43.6, 49.8, 59.5, 76.4, 147.7};

    /** Erosion of the coast, from how high the land rises behind it: the steepest coasts get the lowest (stony shore). */
    public static double coastErosion(double rise) {
        return inverse(E_ALL, 1 - rankTable(RISE, rise));
    }

    /** Weirdness: its size from a noise of its own (vanilla's spread outside the valleys), its sign as given. */
    public double ridges(double sign, double x, double z) {
        double r = rank(wNoise, Noise.fbm(seed ^ W_SALT, x / W_SCALE, z / W_SCALE, 3));
        return Math.copySign(inverse(W_ABS, r), sign);
    }

    /** Multi-noise temperature on land from our warmth (apart from mountain and crust) and the vanilla temperature noise. */
    public double temperature(double warmth, double crust, double mountain, double vanilla) {
        double z = RHO * normal(ranks(mountain, crust, warmth, 0)[1]) + REST * normal(rankTable(T_ALL, vanilla));
        return inverse(T_ALL, cdf(z));
    }

    /** Multi-noise temperature at sea, from the warmth by its spread over the sea. */
    public double seaTemperature(double warmth, double vanilla) {
        double z = RHO * normal(rank(seaWarmth, warmth)) + REST * normal(rankTable(T_ALL, vanilla));
        return inverse(T_ALL, cdf(z));
    }

    /** Multi-noise vegetation (humidity) on land from our dryness (the drier, the lower; apart from the rest) and the vanilla noise. */
    public double vegetation(double aridity, double warmth, double crust, double mountain, double vanilla) {
        double z = RHO * normal(ranks(mountain, crust, warmth, aridity)[2]) + REST * normal(rankTable(H_ALL, vanilla));
        return inverse(H_ALL, cdf(z));
    }

    /**
     * Multi-noise vegetation at sea: the vanilla noise itself (our dryness is 0 over the whole sea). Only the caves
     * under the sea depend on it (lush caves).
     */
    public double seaVegetation(double vanilla) {
        return vanilla;
    }

    // ---------------------------------------------------------------- ranks

    /** Share of the sorted samples below v, 0 .. 1, interpolated; a value many samples share gets the middle of them. */
    static double rank(float[] sorted, double v) {
        int n = sorted.length;
        if (n == 1) return 0.5;
        float f = (float) v;
        int lo = lowerBound(sorted, f), hi = upperBound(sorted, f);   // samples [lo, hi) equal v
        if (hi > lo) return (lo + hi - 1) / 2.0 / (n - 1);
        if (lo == 0) return 0;
        if (lo == n) return 1;
        return (lo - 1 + (v - sorted[lo - 1]) / (sorted[lo] - sorted[lo - 1])) / (n - 1);
    }

    private static int lowerBound(float[] a, float v) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] < v) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    private static int upperBound(float[] a, float v) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] <= v) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    /** Rank of v in an evenly spaced quantile table. */
    static double rankTable(double[] q, double v) {
        int n = q.length - 1;
        if (v <= q[0]) return 0;
        if (v >= q[n]) return 1;
        for (int i = 1; i <= n; i++)
            if (v <= q[i]) return (i - 1 + (v - q[i - 1]) / (q[i] - q[i - 1])) / n;
        return 1;
    }

    /** The value at rank r (0 .. 1) of an evenly spaced quantile table. */
    static double inverse(double[] q, double r) {
        int n = q.length - 1;
        double p = Math.max(0, Math.min(1, r)) * n;
        int i = Math.min(n - 1, (int) p);
        return q[i] + (p - i) * (q[i + 1] - q[i]);
    }

    // Acklam's rational approximation of the normal quantile
    private static final double[] NA = {-3.969683028665376e+01, 2.209460984245205e+02, -2.759285104469687e+02, 1.383577518672690e+02, -3.066479806614716e+01, 2.506628277459239e+00};
    private static final double[] NB = {-5.447609879822406e+01, 1.615858368580409e+02, -1.556989798598866e+02, 6.680131188771972e+01, -1.328068155288572e+01};
    private static final double[] NC = {-7.784894002430293e-03, -3.223964580411365e-01, -2.400758277161838e+00, -2.549732539343734e+00, 4.374664141464968e+00, 2.938163982698783e+00};
    private static final double[] ND = {7.784695709041462e-03, 3.224671290700398e-01, 2.445134137142996e+00, 3.754408661907416e+00};

    /** Standard normal score of a rank (kept off the very ends). */
    static double normal(double r) {
        double p = Math.max(1e-4, Math.min(1 - 1e-4, r));
        double[] a = NA, b = NB, c = NC, d = ND;
        if (p < 0.02425) {
            double q = Math.sqrt(-2 * Math.log(p));
            return (((((c[0] * q + c[1]) * q + c[2]) * q + c[3]) * q + c[4]) * q + c[5]) / ((((d[0] * q + d[1]) * q + d[2]) * q + d[3]) * q + 1);
        }
        if (p > 1 - 0.02425) {
            double q = Math.sqrt(-2 * Math.log(1 - p));
            return -(((((c[0] * q + c[1]) * q + c[2]) * q + c[3]) * q + c[4]) * q + c[5]) / ((((d[0] * q + d[1]) * q + d[2]) * q + d[3]) * q + 1);
        }
        double q = p - 0.5, r2 = q * q;
        return (((((a[0] * r2 + a[1]) * r2 + a[2]) * r2 + a[3]) * r2 + a[4]) * r2 + a[5]) * q
                / (((((b[0] * r2 + b[1]) * r2 + b[2]) * r2 + b[3]) * r2 + b[4]) * r2 + 1);
    }

    /** Standard normal distribution function. */
    static double cdf(double z) {
        double t = 1 / (1 + 0.2316419 * Math.abs(z));
        double y = 1 - 0.3989422804014327 * Math.exp(-z * z / 2)
                * t * (0.319381530 + t * (-0.356563782 + t * (1.781477937 + t * (-1.821255978 + t * 1.330274429))));
        return z >= 0 ? y : 1 - y;
    }
}
