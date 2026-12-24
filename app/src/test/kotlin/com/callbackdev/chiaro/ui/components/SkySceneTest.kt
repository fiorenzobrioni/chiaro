package com.callbackdev.chiaro.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.callbackdev.chiaro.domain.model.CloudLayers
import com.callbackdev.chiaro.ui.theme.SkyPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The canvas' scene (DESIGN §3.9): drawn from the data, and never brighter than what §3.6's
 * scrim is measured against.
 */
class SkySceneTest {

    /** What falls keeps a light of its own (16 nov 2026): on a night without a moon the
     * clouds' lit colour is all but the deck's, and the flakes drawn in it were not seen. */
    @Test
    fun `what falls is drawn in a light that a moonless night does not take away`() {
        val night = scene(alt = -30.0, cloud = 100, precip = 80, fall = SkyFall.SNOW)
        assertTrue("the clouds are dark: ${night.lit.luminance()}", night.lit.luminance() < 0.05f)
        assertEquals(FallLightFloor, night.fallLight.luminance(), 0.01f)
        // Under a full moon the clouds' light is close to the floor already, and by day it is
        // far over it: there the fall is drawn in the clouds' own light, as it was.
        val moonlit = scene(alt = -30.0, cloud = 100, precip = 80, fall = SkyFall.SNOW, moonAlt = 50.0, moonIllum = 1.0)
        assertTrue(moonlit.fallLight.luminance() >= moonlit.lit.luminance())
        assertTrue(moonlit.fallLight.luminance() < 2f * FallLightFloor)
        val day = scene(alt = 40.0, cloud = 100, precip = 80, fall = SkyFall.SNOW)
        assertEquals(day.lit, day.fallLight)
        // Never over the cap the scrim is measured against.
        assertTrue(night.fallLight.luminance() <= night.maxLuminance)
    }

    @Test
    fun `a floor of light keeps a colour that has it, lifts one that has not, and makes a grey of black`() {
        val bright = Color(0.8f, 0.8f, 0.9f)
        assertEquals(bright, floorLuminance(bright, 0.10f))
        val dark = Color(0.10f, 0.11f, 0.16f)
        val lifted = floorLuminance(dark, 0.10f)
        assertEquals(0.10f, lifted.luminance(), 0.005f)
        assertTrue("the hue is kept: blue still leads", lifted.blue > lifted.red)
        val grey = floorLuminance(Color.Black, 0.10f)
        assertEquals(0.10f, grey.luminance(), 0.005f)
        assertEquals(grey.red, grey.blue, 0f)
        // A scene made by hand, with no light of its own for the fall, draws it in the clouds'.
        val plain = scene().copy(fallLit = Color.Transparent)
        assertEquals(plain.lit, plain.fallLight)
    }

    private fun scene(
        palette: SkyPalette = SkyPalette.Paper,
        alt: Double = 40.0,
        cloud: Int = 40,
        precip: Int = 0,
        fall: SkyFall = SkyFall.NONE,
        moonAlt: Double = -20.0,
        moonIllum: Double = 0.0,
        moonLimb: Double = 0.0,
        layers: CloudLayers? = null,
        windKph: Double = 15.0,
        windFrom: Int = 270,
        southern: Boolean = false,
        galactic: SkyFrame? = null,
        facing: Double? = null,
        turn: Double = 0.0,
        fog: Float = 0f,
        thunder: Boolean = false,
        radiant: Offset? = null,
        sunAz: Double = 180.0
    ) = skyScene(
        palette = palette,
        gradient = palette.gradient(alt, cloud, precip, moonIllum, moonAlt),
        sunAltitudeDeg = alt,
        sunAzimuthDeg = sunAz,
        moonAltitudeDeg = moonAlt,
        moonAzimuthDeg = 150.0,
        moonIllumination = moonIllum,
        moonLimbAngleDeg = moonLimb,
        southern = southern,
        cloudPct = cloud,
        layers = layers,
        precipPct = precip,
        fall = fall,
        fallMmPerHour = 2.0,
        windKph = windKph,
        windFromDeg = windFrom,
        galactic = galactic,
        facingDeg = facing,
        turnDeg = turn,
        fog = fog,
        thunder = thunder,
        radiant = radiant
    )

    // ------------------------------------------------ the review of the sky, 9 nov 2026

    /** Fog is drawn on the hour that has it, and what is over it is not seen through it. */
    @Test
    fun `a fog hides the stars, the disc and the rim, and wears the clouds' light without their hue`() {
        val clear = scene(alt = -30.0, cloud = 0)
        val foggy = scene(alt = -30.0, cloud = 0, fog = 1f)
        assertEquals(0f, clear.fog, 0f)
        assertEquals(1f, foggy.fog, 0f)
        assertTrue(clear.stars > 0.9f)
        assertEquals(0f, foggy.stars, 0f)
        assertEquals(0f, foggy.planets, 0f)
        val day = scene(alt = 30.0, cloud = 10, fog = 1f)
        val open = scene(alt = 30.0, cloud = 10)
        assertTrue("the disc is all but gone", day.sun!!.disc < open.sun!!.disc * 0.2f)
        assertEquals(0f, day.glow, 0f)
        assertEquals(0f, day.rays, 0f)
        // The fog's colour: between the clouds' two, and nearly a grey.
        val c = day.fogColor
        assertTrue(c.luminance() <= day.maxLuminance + 1e-3f)
        assertTrue(c.luminance() > day.shade.luminance() && c.luminance() < day.lit.luminance() + 1e-3f)
        val spread = maxOf(c.red, c.green, c.blue) - minOf(c.red, c.green, c.blue)
        val shadeSpread = maxOf(day.shade.red, day.shade.green, day.shade.blue) - minOf(day.shade.red, day.shade.green, day.shade.blue)
        assertTrue("the fog ($spread) has less hue than the shade ($shadeSpread)", spread < shadeSpread)
    }

    /** A kilometre is the thinnest fog there is and the canvas draws it so; 200 m is full. */
    @Test
    fun `the fog is as thick as its visibility says`() {
        assertEquals(1f, fogDensity(0.1), 1e-6f)
        assertEquals(1f, fogDensity(0.2), 1e-6f)
        assertEquals(FogThin, fogDensity(1.0), 1e-6f)
        assertEquals(FogThin, fogDensity(3.0), 1e-6f)
        assertTrue(fogDensity(0.5) > fogDensity(0.8))
        // No number: the witnesses called it, and the canvas draws neither the thinnest nor the thickest.
        assertTrue(fogDensity(null) > FogThin && fogDensity(null) < 1f)
    }

    @Test
    fun `a thunderstorm darkens the deck and nothing else flashes`() {
        val rain = scene(cloud = 100, precip = 90, fall = SkyFall.RAIN)
        val storm = scene(cloud = 100, precip = 90, fall = SkyFall.RAIN, thunder = true)
        assertEquals(0f, rain.storm, 0f)
        assertEquals(1f, storm.storm, 0f)
        assertTrue(storm.lit.luminance() < rain.lit.luminance())
        assertTrue(storm.shade.luminance() < rain.shade.luminance())
    }

    /** The horizon lights up toward a low sun: most around the horizon, nothing at noon or at night. */
    @Test
    fun `the low sun's side of the sky is the golden hour's and the dusk's`() {
        assertEquals(0f, scene(alt = 40.0, cloud = 0).lowSun, 0f)
        assertEquals(0f, scene(alt = -12.0, cloud = 0).lowSun, 0f)
        val golden = scene(alt = 2.0, cloud = 0).lowSun
        assertTrue("at 2° it is nearly all there: $golden", golden > 0.9f)
        assertTrue(scene(alt = 10.0, cloud = 0).lowSun in 0.05f..golden)
        assertTrue(scene(alt = -6.0, cloud = 0).lowSun in 0.05f..golden)
        // A deck that takes the light takes most of it, and where the sun stands is the sun's place.
        assertTrue(scene(alt = 2.0, cloud = 100).lowSun < golden * 0.5f)
        assertEquals(bodyAcross(250.0, false), scene(alt = 2.0, sunAz = 250.0).sunAcross, 1e-6f)
        // Under the horizon the sun has no mark, and its side of the sky is still known.
        val dusk = scene(alt = -4.0, cloud = 0, sunAz = 265.0)
        assertNull(dusk.sun)
        assertEquals(bodyAcross(265.0, false), dusk.sunAcross, 1e-6f)
        // A window that looks where it wants keeps the lobe only while the disc is in its band.
        assertEquals(0f, scene(alt = -4.0, cloud = 0, facing = 90.0).lowSun, 0f)
        assertTrue(scene(alt = 2.0, cloud = 0, facing = 90.0).lowSun > 0.9f)
    }

    @Test
    fun `the sun's shafts need a broken deck, a sun and a dry hour`() {
        val layers = { pct: Int -> CloudLayers(pct, 0, 0) }
        assertEquals(0f, scene(cloud = 0, layers = layers(0)).rays, 0f)
        assertEquals(0f, scene(cloud = 100, layers = layers(100)).rays, 0f)
        val broken = scene(cloud = 55, layers = layers(55)).rays
        assertTrue("a half deck has them: $broken", broken > 0.4f)
        assertEquals(0f, scene(cloud = 55, layers = layers(55), fall = SkyFall.RAIN, precip = 80).rays, 0f)
        assertEquals(0f, scene(alt = -3.0, cloud = 55, layers = layers(55)).rays, 0f)
        // A veil over the deck dims the disc and the shafts with it.
        assertTrue(scene(cloud = 100, layers = CloudLayers(55, 0, 100)).rays < broken)
    }

    @Test
    fun `a meteor needs a peak night, its radiant up, the dark and an open sky`() {
        val radiant = Offset(20f, 40f)
        assertEquals(0f, scene(alt = -30.0, cloud = 0).meteors, 0f)
        assertEquals(0f, scene(alt = 30.0, cloud = 0, radiant = radiant).meteors, 0f)
        assertEquals(0f, scene(alt = -30.0, cloud = 0, radiant = Offset(20f, -5f)).meteors, 0f)
        assertEquals(0f, scene(alt = -30.0, cloud = 100, radiant = radiant).meteors, 0f)
        val dark = scene(alt = -30.0, cloud = 0, radiant = radiant)
        assertEquals(1f, dark.meteors, 1e-6f)
        assertEquals(radiant, dark.radiant)
        val moonlit = scene(alt = -30.0, cloud = 0, radiant = radiant, moonAlt = 50.0, moonIllum = 1.0)
        assertEquals(0.5f, moonlit.meteors, 1e-3f)
    }

    /** The horizon's colour reaches the clouds as far as the sun does (10 nov 2026): under a
     * deck that takes the light the clouds keep that hour's brightness and lose its hue. */
    @Test
    fun `a closed deck at sunset is grey, a broken one is lit by the horizon`() {
        fun hue(c: Color) = maxOf(c.red, c.green, c.blue) - minOf(c.red, c.green, c.blue)
        val broken = scene(alt = 1.0, cloud = 30, layers = CloudLayers(30, 0, 0))
        val closed = scene(alt = 1.0, cloud = 100, layers = CloudLayers(100, 0, 0))
        val wet = scene(alt = 1.0, cloud = 100, layers = CloudLayers(100, 0, 0), precip = 94, fall = SkyFall.RAIN)
        assertTrue("a broken deck's clouds wear the horizon: ${hue(broken.lit)}", hue(broken.lit) > 0.12f)
        assertTrue("a closed deck's hardly do: ${hue(closed.lit)}", hue(closed.lit) < hue(broken.lit) * 0.35f)
        assertTrue("nor a wet one's: ${hue(wet.lit)}", hue(wet.lit) < 0.04f)
        // The brightness is the hour's, not noon's: the hue went, the light did not come.
        val noon = scene(alt = 50.0, cloud = 100, layers = CloudLayers(100, 0, 0))
        assertTrue(closed.lit.luminance() < noon.lit.luminance())
        // A veil alone takes three tenths of the light and three tenths of the hue's four fifths.
        val veiled = scene(alt = 1.0, cloud = 100, layers = CloudLayers(0, 0, 100))
        assertTrue(hue(veiled.lit) > hue(closed.lit) * 2f)
        // By day there is no horizon's colour to take: over 14° the rule is not in play, and
        // a closed deck at 20° is the colour it is at 50°.
        assertEquals(noon.lit, scene(alt = 20.0, cloud = 100, layers = CloudLayers(100, 0, 0)).lit)
    }

    @Test
    fun `the moon's face is turned as its north is`() {
        val s = skyScene(
            SkyPalette.Paper, SkyPalette.Paper.gradient(-30.0), -30.0, 300.0, 40.0, 150.0, 0.9, 0.0, false, 0, null, 0,
            SkyFall.NONE, 0.0, 10.0, 270, moonNorthAngleDeg = 132.0
        )
        assertEquals(132f, s.moon!!.northAngleDeg, 1e-6f)
        assertEquals(90f, scene(alt = -30.0, moonAlt = 40.0, moonIllum = 0.9).moon!!.northAngleDeg, 1e-6f)
    }

    /** The clouds are drawn under the scrim like the gradient, so they may never be brighter
     * than the stop §3.6 measured white against: at any altitude, any cover, any rain. */
    @Test
    fun `no cloud is brighter than the scrim's brightest stop`() {
        listOf(SkyPalette.Paper, SkyPalette.Vivid).forEach { palette ->
            val max = palette.brightestBottomStop().luminance()
            var alt = -90.0
            while (alt <= 90.0) {
                listOf(0, 30, 60, 100).forEach { cloud ->
                    listOf(0, 80).forEach { precip ->
                        val s = scene(palette, alt, cloud, precip, moonAlt = 40.0, moonIllum = 1.0)
                        assertTrue("lit at $alt° $cloud%", s.lit.luminance() <= max + 1e-4f)
                        assertTrue("shade at $alt° $cloud%", s.shade.luminance() <= max + 1e-4f)
                        assertEquals(max, s.maxLuminance, 1e-6f)
                    }
                }
                alt += 2.0
            }
        }
    }

    @Test
    fun `capping keeps a colour's hue and lowers only what is over`() {
        val dim = Color(0.2f, 0.3f, 0.4f)
        assertEquals(dim, capLuminance(dim, 0.9f))
        val capped = capLuminance(Color.White, 0.5f)
        assertEquals(0.5f, capped.luminance(), 0.01f)
        assertEquals(capped.red, capped.blue, 1e-3f)
    }

    /** Stars only where they are: a dark sky, a clear one, washed out by a bright moon. */
    @Test
    fun `stars need the dark, an open sky and no bright moon`() {
        assertEquals(0f, scene(alt = 30.0, cloud = 0).stars, 0f)
        assertEquals(0f, scene(alt = -30.0, cloud = 100).stars, 0f)
        val dark = scene(alt = -30.0, cloud = 0).stars
        assertTrue(dark > 0.9f)
        assertTrue(scene(alt = -30.0, cloud = 0, moonAlt = 40.0, moonIllum = 1.0).stars < dark * 0.5f)
        assertEquals(0f, scene(alt = -7.0, cloud = 0).stars, 0f)
    }

    /** The planets come out before the stars: in the dusk at −4° Venus shows and no star does. */
    @Test
    fun `the planets come out before the stars`() {
        assertEquals(0f, scene(alt = 10.0, cloud = 0).planets, 0f)
        assertEquals(0f, scene(alt = -1.0, cloud = 0).planets, 0f)
        val dusk = scene(alt = -4.0, cloud = 0)
        assertTrue("Venus at −4°: ${dusk.planets}", dusk.planets > 0.1f)
        assertEquals(0f, dusk.stars, 0f)
        val night = scene(alt = -10.0, cloud = 0)
        assertEquals(1f, night.planets, 1e-6f)
        assertTrue(night.planets >= night.stars)
        assertEquals(0f, scene(alt = -10.0, cloud = 100).planets, 0f)
        // A moon dims a planet by a third at most, a star by two thirds.
        val moon = scene(alt = -30.0, cloud = 0, moonAlt = 40.0, moonIllum = 1.0)
        assertTrue(moon.planets > 0.65f)
        assertTrue(moon.planets > moon.stars)
    }

    /** The Milky Way needs more dark than the stars: an open, moonless sky, and the frame to draw it in. */
    @Test
    fun `the Milky Way needs a darker sky than the stars`() {
        val frame = SkyFrame(1f, 0f, 0f, 0f, 0f, 1f)
        assertEquals(0f, scene(alt = -30.0, cloud = 0).milkyWay, 0f)
        assertEquals(0f, scene(alt = 30.0, cloud = 0, galactic = frame).milkyWay, 0f)
        assertEquals(0f, scene(alt = -30.0, cloud = 100, galactic = frame).milkyWay, 0f)
        val dark = scene(alt = -30.0, cloud = 0, galactic = frame)
        assertTrue(dark.milkyWay > 0.9f)
        assertEquals(frame, dark.galactic)
        val half = scene(alt = -30.0, cloud = 50, galactic = frame)
        assertTrue("half a sky of cloud leaves an eighth of the band", half.milkyWay < 0.15f)
        assertTrue(half.milkyWay < half.stars)
        val moon = scene(alt = -30.0, cloud = 0, moonAlt = 40.0, moonIllum = 1.0, galactic = frame)
        assertTrue(moon.milkyWay < 0.05f)
        assertTrue(moon.milkyWay < moon.stars)
    }

    /** Nothing falls on the canvas unless the hour's state says it does. */
    @Test
    fun `rain and snow only on a wet hour`() {
        assertEquals(0f, scene(precip = 90).rain, 0f)
        assertTrue(scene(fall = SkyFall.RAIN, precip = 90).rain > 0f)
        assertEquals(0f, scene(fall = SkyFall.RAIN).snow, 0f)
        assertTrue(scene(fall = SkyFall.SNOW).snow > 0f)
    }

    /** The clouds drift with the wind, as the reader facing the equator sees it: in the north
     * the west is on the right, in the south on the left; a stronger wind drifts faster. */
    @Test
    fun `the clouds drift where the wind blows`() {
        assertTrue("a wind from the east blows west, to the right", scene(windFrom = 90).drift > 0f)
        assertTrue("a wind from the west blows east, to the left", scene(windFrom = 270).drift < 0f)
        assertTrue(scene(windFrom = 90, southern = true).drift < 0f)
        assertTrue(scene(windFrom = 90, windKph = 40.0).drift > scene(windFrom = 90, windKph = 5.0).drift)
        assertTrue("a wind from the north still breathes", kotlin.math.abs(scene(windFrom = 0).drift) > 0f)
    }

    /** A window that says where it looks sees the wind from there (25 ott 2026): facing west,
     * a wind from the south crosses the view to the right; facing the equator, the window and
     * the bodies' frame agree. The turn reaches the shader as given, past a full circle. */
    @Test
    fun `the clouds drift as seen from where the window looks, and the turn is carried whole`() {
        val west = scene(windFrom = 180, facing = 270.0).drift
        assertTrue("facing west, a wind blowing north crosses to the right", west > 0.5f)
        assertTrue("facing east, to the left", scene(windFrom = 180, facing = 90.0).drift < -0.5f)
        // Along the line of sight the floor alone is left, 0.15 of the wind's speed.
        assertEquals(0.15f * west, kotlin.math.abs(scene(windFrom = 180, facing = 0.0).drift), 1e-4f)
        assertEquals(scene(windFrom = 90).drift, scene(windFrom = 90, facing = 180.0).drift, 1e-5f)
        assertEquals(scene(windFrom = 90, southern = true).drift, scene(windFrom = 90, southern = true, facing = 0.0).drift, 1e-5f)
        assertEquals(0f, scene().turn, 0f)
        assertEquals(400f, scene(turn = 400.0).turn, 0f)
    }

    /**
     * 16 ott 2026: the low and middle layers make the deck, the high one the veil behind it,
     * overlapping at random as the provider's total does; neither more than the total.
     */
    @Test
    fun `the layers split the cover into a deck and a veil`() {
        // No layers: the whole cover is the deck, as before the layers were read.
        assertEquals(0.4f to 0f, cloudDecks(40, null))
        // Layers that explain nothing of a cloudy total do not empty the sky.
        assertEquals(0.6f to 0f, cloudDecks(60, CloudLayers(0, 0, 0)))
        assertEquals(1f to 0f, cloudDecks(100, CloudLayers(100, 0, 0)))
        assertEquals(0f to 1f, cloudDecks(100, CloudLayers(0, 0, 100)))
        // Low and middle overlap at random: 50% and 50% cover 75% of the sky.
        val (deck, veil) = cloudDecks(90, CloudLayers(50, 50, 60))
        assertEquals(0.75f, deck, 1e-6f)
        assertEquals(0.6f, veil, 1e-6f)
        // Never more than the total, which is the number the hero's word comes from.
        assertEquals(0.2f to 0.2f, cloudDecks(20, CloudLayers(80, null, 90)))
        assertEquals(0.75f, scene(cloud = 90, layers = CloudLayers(50, 50, 60)).deck, 1e-6f)
    }

    /**
     * 16 ott 2026: a low deck takes the light, a middle one most of it, a high veil little;
     * a wet hour takes all its cover's; no layers is the cover itself.
     */
    @Test
    fun `the cloud's opacity is its layer's`() {
        assertEquals(0.7f, cloudOpacity(70, null, SkyFall.NONE), 1e-6f)
        assertEquals(1f, cloudOpacity(100, CloudLayers(100, 0, 0), SkyFall.NONE), 1e-6f)
        assertEquals(0.8f, cloudOpacity(100, CloudLayers(0, 100, 0), SkyFall.NONE), 1e-6f)
        assertEquals(0.3f, cloudOpacity(100, CloudLayers(0, 0, 100), SkyFall.NONE), 1e-6f)
        assertEquals(1f, cloudOpacity(100, CloudLayers(0, 0, 100), SkyFall.RAIN), 1e-6f)
        // The README's Milan, 29 Sep at 13:00: 92% of cloud, almost all of it high.
        assertTrue(cloudOpacity(92, CloudLayers(2, 0, 92), SkyFall.NONE) < 0.35f)
        // Never more than the cover.
        assertEquals(0.3f, cloudOpacity(30, CloudLayers(90, 0, 0), SkyFall.NONE), 1e-6f)
        assertEquals(0.3f, scene(cloud = 100, layers = CloudLayers(0, 0, 100)).opacity, 1e-6f)
    }

    /** The light catches the clouds' rims under a high veil, hardly under a low deck. */
    @Test
    fun `the sun's rim light follows the opacity, not the cover`() {
        val veiled = scene(cloud = 100, layers = CloudLayers(0, 0, 100)).glow
        val decked = scene(cloud = 100, layers = CloudLayers(100, 0, 0)).glow
        assertTrue(veiled > decked + 0.3f)
    }

    /**
     * 16 ott 2026: a closed deck is grey, its shade no longer drawn toward the blue of the
     * sky's top stop (the blue hollows of an overcast on a device), and no darker for it.
     */
    @Test
    fun `a closed deck's shade loses its hue and keeps its brightness`() {
        fun chroma(c: Color) = maxOf(c.red, c.green, c.blue) - minOf(c.red, c.green, c.blue)
        val open = scene(cloud = 30, layers = CloudLayers(30, 0, 0)).shade
        val closed = scene(cloud = 100, layers = CloudLayers(100, 0, 0)).shade
        val veiled = scene(cloud = 100, layers = CloudLayers(0, 0, 100)).shade
        assertTrue(chroma(closed) < chroma(open) * 0.5f)
        // Under a high veil the deck is a few puffs, shaded as puffs are.
        assertTrue(chroma(veiled) > chroma(closed) * 2f)
        val toned = grey(closed)
        assertEquals(closed.luminance(), toned.luminance(), 0.01f)
    }

    /**
     * 19 ott 2026: a rain cloud is darker than the sky in its gaps, not lighter. Before, the
     * lit colour ignored the rain while the gradient dimmed under it (§3.3), and a 94% deck at
     * 90% of rain drew light grey clouds over dark blue holes. Now the sky's mid and bottom
     * stops sit between the clouds' two colours (the top stop stays darker, §3.3's own number).
     */
    @Test
    fun `a likely rain darkens the clouds, and the sky's mid stop sits between their colours`() {
        val layers = CloudLayers(90, 40, 20)
        val dry = scene(cloud = 95, layers = layers)
        val wet = scene(cloud = 95, layers = layers, precip = 90, fall = SkyFall.RAIN)
        assertTrue(wet.lit.luminance() < dry.lit.luminance() * 0.75f)
        val sky = SkyPalette.Paper.gradient(40.0, 95, 90)
        assertTrue(wet.shade.luminance() < sky.mid.luminance())
        assertTrue(sky.mid.luminance() < wet.lit.luminance())
        assertTrue(sky.bottom.luminance() < wet.lit.luminance())
        // A dry hour is as it was.
        assertEquals(dry.lit, scene(cloud = 95, layers = layers, precip = 0).lit)
    }

    /**
     * 19 ott 2026: the sun and the moon are the scene's, placed by the bodies' rules in the
     * same frame the clouds' light is, and only while they are up.
     */
    @Test
    fun `the sun's mark stands where the bodies' rules put it, and only while it is up`() {
        val s = scene(alt = 30.0)
        val sun = requireNotNull(s.sun)
        assertEquals(bodyAcross(180.0, southern = false), sun.across, 1e-6f)
        assertEquals(bodyUp(30.0), sun.up, 1e-6f)
        assertEquals(1f, sun.disc, 1e-6f)
        assertEquals(0f, sun.warmth, 1e-6f)
        assertTrue(scene(alt = 3.0).sun!!.warmth > 0.7f)
        assertNull(scene(alt = -1.0).sun)
        // The light the clouds read is the sun's own place, the same two numbers.
        assertEquals(Offset(sun.across, sun.up), s.light)
    }

    /** The deck hides a disc pixel by pixel in the shader, so only the high veil dims it here;
     * the glow in front of the clouds reads the whole opacity, and a wet hour takes it all. */
    @Test
    fun `a deck leaves the sun's disc to the shader, a veil dims it, a wet hour takes it`() {
        val decked = scene(cloud = 100, layers = CloudLayers(100, 0, 0)).sun!!
        val veiled = scene(cloud = 100, layers = CloudLayers(0, 0, 100)).sun!!
        assertEquals(1f, decked.disc, 1e-6f)
        assertEquals(0.7f, veiled.disc, 1e-6f)
        assertTrue(decked.spread > veiled.spread)
        assertTrue(decked.glowMid > veiled.glowMid)
        val wet = scene(cloud = 100, layers = CloudLayers(100, 0, 0), precip = 90, fall = SkyFall.RAIN).sun!!
        assertEquals(0f, wet.disc, 1e-6f)
    }

    @Test
    fun `the moon's mark wears its phase and its veil`() {
        val night = scene(alt = -30.0, moonAlt = 40.0, moonIllum = 0.3, moonLimb = -35.0)
        val moon = requireNotNull(night.moon)
        // The bright limb's angle is the place's, carried as it is (step 6).
        assertEquals(-35f, moon.limbAngleDeg, 1e-6f)
        assertEquals(150f, scene(alt = -30.0, moonAlt = 40.0, moonIllum = 0.3, moonLimb = 150.0).moon!!.limbAngleDeg, 1e-6f)
        assertEquals(0.95f, moon.disc, 1e-6f)
        assertEquals(0.3f, moon.illumination, 1e-6f)
        assertEquals(Offset(moon.across, moon.up), night.light)
        assertNull(scene(moonAlt = -5.0).moon)
        // By day the moon is the pale thing it is; behind a closed low deck, at night, its disc
        // is the shader's to hide and its glow stays, dimmer and wider.
        assertEquals(0.55f, scene(alt = 30.0, moonAlt = 20.0, moonIllum = 0.8).moon!!.disc, 1e-6f)
        // Through the twilight it is between the two (24 nov 2026), and a day moon has no glow.
        assertEquals(0.75f, scene(alt = 0.0, moonAlt = 20.0, moonIllum = 0.8).moon!!.disc, 1e-6f)
        assertEquals(0f, scene(alt = 30.0, moonAlt = 20.0, moonIllum = 0.8).moon!!.glow, 0f)
        assertTrue(moon.glow > 0.5f)
        val decked = scene(alt = -30.0, moonAlt = 40.0, moonIllum = 1.0, cloud = 100, layers = CloudLayers(100, 0, 0)).moon!!
        assertEquals(0.95f, decked.disc, 1e-6f)
        assertTrue(decked.glow in 0.3f..0.5f)
        assertTrue(decked.spread > 1.2f)
    }

    /** 24 nov 2026: the dark part is a thin crescent's in the dark, and the face warms near
     * the horizon as the sun does. */
    @Test
    fun `the moon's mark has the earth's light on a thin crescent only, and warms near the horizon`() {
        assertEquals(EarthshineLight, scene(alt = -30.0, moonAlt = 20.0, moonIllum = 0.05).moon!!.earthshine, 1e-6f)
        assertEquals(0f, scene(alt = -30.0, moonAlt = 40.0, moonIllum = 0.5).moon!!.earthshine, 0f)
        assertEquals(0f, scene(alt = -30.0, moonAlt = 40.0, moonIllum = 1.0).moon!!.earthshine, 0f)
        assertEquals("none by day, a new moon beside the sun included", 0f, scene(alt = 30.0, moonAlt = 28.0, moonIllum = 0.01).moon!!.earthshine, 0f)
        assertEquals(SkyPalette.MoonFace, scene(alt = -30.0, moonAlt = 40.0, moonIllum = 1.0).moon!!.color)
        assertEquals(SkyPalette.MoonFace, scene(alt = -30.0, moonAlt = 12.0, moonIllum = 1.0).moon!!.color)
        val rising = scene(alt = -30.0, moonAlt = 0.5, moonIllum = 1.0).moon!!.color
        val climbing = scene(alt = -30.0, moonAlt = 6.0, moonIllum = 1.0).moon!!.color
        assertTrue("a moon just risen is amber: $rising", rising.red - rising.blue > 0.3f)
        assertTrue("and halfway up, halfway: $climbing", climbing.red - climbing.blue in 0.1f..0.3f)
        // In the dark only (the control review): by day a low moon is the white it was.
        assertEquals(SkyPalette.MoonFace, scene(alt = 30.0, moonAlt = 0.5, moonIllum = 1.0).moon!!.color)
        val atSunset = scene(alt = 0.0, moonAlt = 0.5, moonIllum = 1.0).moon!!.color
        assertTrue("at sunset, half of it: $atSunset", atSunset.red - atSunset.blue in 0.1f..0.3f)
    }

    /**
     * Step 3 (19 ott 2026): the clouds' light is the sun's or the moon's, whichever gives more;
     * at dusk the sun lights them from under the horizon, and without either they are flat.
     */
    @Test
    fun `at dusk the sun lights the clouds from below the band, and without a light they are flat`() {
        val dusk = scene(alt = -3.0, cloud = 40)
        assertTrue("the light is under the band at −3°", dusk.light.y < 0f)
        assertEquals(-0.25f, dusk.light.y, 1e-6f)
        assertTrue("the dusk still lights the clouds", dusk.lightAmount > 0.5f)
        assertTrue("and they are warm", dusk.lit.red > dusk.lit.blue)
        assertEquals(0f, scene(alt = -30.0, cloud = 40).lightAmount, 1e-6f)
        assertEquals(1f, scene(alt = 30.0, cloud = 40).lightAmount, 1e-6f)
        // The rim light follows the light there is: some at dusk, none on a moonless night.
        assertTrue(dusk.glow > 0.3f)
        assertEquals(0f, scene(alt = -30.0, cloud = 40).glow, 0f)
    }

    @Test
    fun `the light is the body that gives more of it, not the sun by default`() {
        // A thin crescent at dusk: the sun, still, from under the horizon.
        val dusk = scene(alt = -3.0, moonAlt = 30.0, moonIllum = 0.2)
        assertTrue(dusk.light.y < 0f)
        assertEquals(bodyAcross(180.0, southern = false), dusk.light.x, 1e-6f)
        // The same crescent at −12°: the moon.
        val night = scene(alt = -12.0, moonAlt = 30.0, moonIllum = 0.2)
        assertEquals(bodyAcross(150.0, southern = false), night.light.x, 1e-6f)
        assertEquals(bodyUp(30.0), night.light.y, 1e-6f)
        assertEquals(0.2f, night.lightAmount, 0.01f)
    }

    @Test
    fun `a grey keeps its colour's luminance`() {
        val c = Color(0.35f, 0.55f, 0.85f)
        val g = grey(c)
        assertEquals(c.luminance(), g.luminance(), 1e-3f)
        assertEquals(g.red, g.blue, 1e-6f)
        assertEquals(g.red, g.green, 1e-6f)
    }

    /** The clock runs for a sky that has something to move, and for no other (10 nov 2026). */
    @Test
    fun `a clear day has nothing to move, a cloud, a star or a fall has`() {
        assertFalse("a clear noon", scene(cloud = 0).moves())
        assertFalse("a clear dusk, planets out and no star yet", scene(alt = -4.0, cloud = 0).moves())
        assertTrue("a deck", scene(cloud = 40).moves())
        assertTrue("a veil", scene(cloud = 30, layers = CloudLayers(0, 0, 30)).moves())
        assertTrue("the stars", scene(alt = -30.0, cloud = 0).moves())
        assertTrue("a fog", scene(cloud = 0, fog = 0.8f).moves())
        assertTrue("rain", scene(cloud = 0, fall = SkyFall.RAIN, precip = 90).moves())
        assertTrue("snow", scene(cloud = 0, fall = SkyFall.SNOW, precip = 90).moves())
    }

    /** The wind that changes moves the clouds from where they are (23 dic 2026): ten minutes at
     * one wind and a step at another are not ten minutes at the other. */
    @Test
    fun `a new wind carries the sky on from where it was`() {
        val ten = carried(0f, 0f, 600f, 4f)
        assertEquals(2_400f, ten, 1e-3f)
        assertEquals(2_400f - 0.5f, carried(ten, 600f, 600.1f, -5f), 1e-2f)
        assertEquals("a clock at its wrap starts again", 0f, carried(ten, 3_599.9f, 0f, 4f), 0f)
    }
}
