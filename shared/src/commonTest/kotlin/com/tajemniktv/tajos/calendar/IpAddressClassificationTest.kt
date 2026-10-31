package com.tajemniktv.tajos.calendar

import kotlin.test.*

class IpAddressClassificationTest {
    @Test
    fun testIpv4LoopbackAndLinkLocalBoundaries() {
        for (host in listOf("127.0.0.0", "127.255.255.255")) {
            assertTrue(assertNotNull(parseIpAddress(host)).isLoopback(), host)
        }
        for (host in listOf("126.255.255.255", "128.0.0.0")) {
            assertFalse(assertNotNull(parseIpAddress(host)).isLoopback(), host)
        }
        for (host in listOf("169.254.0.0", "169.254.255.255")) {
            assertTrue(assertNotNull(parseIpAddress(host)).isLinkLocal(), host)
        }
        for (host in listOf("169.253.255.255", "169.255.0.0")) {
            assertFalse(assertNotNull(parseIpAddress(host)).isLinkLocal(), host)
        }
    }

    @Test
    fun testIpv6LoopbackBoundaries() {
        for (host in listOf("::1", "0:0:0:0:0:0:0:1")) {
            assertTrue(assertNotNull(parseIpAddress(host)).isLoopback(), host)
        }
        for (host in listOf("::", "::2", "1::1")) {
            assertFalse(assertNotNull(parseIpAddress(host)).isLoopback(), host)
        }
    }

    @Test
    fun testIpv4SiteLocalEdges() {
        // 10.x.x.x boundary
        assertTrue(parseIpAddress("10.0.0.0")!!.isSiteLocal())
        assertTrue(parseIpAddress("10.255.255.255")!!.isSiteLocal())
        assertFalse(assertNotNull(parseIpAddress("9.255.255.255")).isSiteLocal())
        assertFalse(assertNotNull(parseIpAddress("11.0.0.0")).isSiteLocal())

        // 172.16.x.x - 172.31.x.x boundaries
        assertTrue(parseIpAddress("172.16.0.0")!!.isSiteLocal())
        assertTrue(parseIpAddress("172.31.255.255")!!.isSiteLocal())
        assertFalse(parseIpAddress("172.15.255.255")!!.isSiteLocal())
        assertFalse(parseIpAddress("172.32.0.0")!!.isSiteLocal())

        // 192.168.x.x boundary
        assertTrue(parseIpAddress("192.168.0.0")!!.isSiteLocal())
        assertTrue(parseIpAddress("192.168.255.255")!!.isSiteLocal())
        assertFalse(parseIpAddress("192.167.255.255")!!.isSiteLocal())
        assertFalse(assertNotNull(parseIpAddress("192.169.0.0")).isSiteLocal())
    }

    @Test
    fun testIpv6SiteLocalEdges() {
        // fc00::/7 (fc00:: to fdff:ffff:ffff:ffff:ffff:ffff:ffff:ffff)
        assertTrue(parseIpAddress("fc00::")!!.isSiteLocal())
        assertTrue(parseIpAddress("fdff:ffff:ffff:ffff:ffff:ffff:ffff:ffff")!!.isSiteLocal())

        // Edge out of bounds
        assertFalse(parseIpAddress("fbff:ffff:ffff:ffff:ffff:ffff:ffff:ffff")!!.isSiteLocal())
        assertFalse(parseIpAddress("fe00::")!!.isSiteLocal())
    }

    @Test
    fun testIpv6LinkLocalEdges() {
        // fe80::/10 (fe80:: to febf:ffff:ffff:ffff:ffff:ffff:ffff:ffff)
        assertTrue(parseIpAddress("fe80::")!!.isLinkLocal())
        assertTrue(parseIpAddress("febf:ffff:ffff:ffff:ffff:ffff:ffff:ffff")!!.isLinkLocal())

        // Out of bounds
        assertFalse(parseIpAddress("fe7f:ffff:ffff:ffff:ffff:ffff:ffff:ffff")!!.isLinkLocal())
        assertFalse(parseIpAddress("fec0::")!!.isLinkLocal())
    }

    @Test
    fun testIpv4() {
        val loopback = parseIpAddress("127.0.0.1")
        assertNotNull(loopback)
        assertTrue(loopback.isLoopback())

        val privateA = parseIpAddress("10.1.2.3")
        assertNotNull(privateA)
        assertTrue(privateA.isSiteLocal())

        val privateB = parseIpAddress("172.16.0.1")
        assertNotNull(privateB)
        assertTrue(privateB.isSiteLocal())

        val privateC = parseIpAddress("192.168.0.1")
        assertNotNull(privateC)
        assertTrue(privateC.isSiteLocal())

        val linkLocal = parseIpAddress("169.254.1.2")
        assertNotNull(linkLocal)
        assertTrue(linkLocal.isLinkLocal())

        val publicIp = parseIpAddress("8.8.8.8")
        assertNotNull(publicIp)
        assertFalse(publicIp.isPrivateOrLocal())
    }

    @Test
    fun testIpv6() {
        val loopback = parseIpAddress("::1")
        assertNotNull(loopback)
        assertTrue(loopback.isLoopback())

        val loopbackFull = parseIpAddress("0:0:0:0:0:0:0:1")
        assertNotNull(loopbackFull)
        assertTrue(loopbackFull.isLoopback())

        val siteLocal = parseIpAddress("fd12::2")
        assertNotNull(siteLocal)
        assertTrue(siteLocal.isSiteLocal())

        val publicIpv6 = parseIpAddress("2606:4700:4700::1111")
        assertNotNull(publicIpv6)
        assertFalse(publicIpv6.isPrivateOrLocal())
    }

    @Test
    fun testIsPrivateOrLocal() {
        val loopbackV4 = parseIpAddress("127.0.0.1")
        assertNotNull(loopbackV4)
        assertTrue(loopbackV4.isPrivateOrLocal())

        val loopbackV6 = parseIpAddress("::1")
        assertNotNull(loopbackV6)
        assertTrue(loopbackV6.isPrivateOrLocal())

        val linkLocalV4 = parseIpAddress("169.254.1.2")
        assertNotNull(linkLocalV4)
        assertTrue(linkLocalV4.isPrivateOrLocal())

        val linkLocalV6 = parseIpAddress("fe80::1")
        assertNotNull(linkLocalV6)
        assertTrue(linkLocalV6.isPrivateOrLocal())

        val siteLocalV4_10 = parseIpAddress("10.0.0.1")
        assertNotNull(siteLocalV4_10)
        assertTrue(siteLocalV4_10.isPrivateOrLocal())

        val siteLocalV4_172 = parseIpAddress("172.16.0.1")
        assertNotNull(siteLocalV4_172)
        assertTrue(siteLocalV4_172.isPrivateOrLocal())

        val siteLocalV4_192 = parseIpAddress("192.168.1.1")
        assertNotNull(siteLocalV4_192)
        assertTrue(siteLocalV4_192.isPrivateOrLocal())

        val siteLocalV6 = parseIpAddress("fd00::1")
        assertNotNull(siteLocalV6)
        assertTrue(siteLocalV6.isPrivateOrLocal())

        val publicV4 = parseIpAddress("8.8.8.8")
        assertNotNull(publicV4)
        assertFalse(publicV4.isPrivateOrLocal())

        val publicV6 = parseIpAddress("2001:4860:4860::8888")
        assertNotNull(publicV6)
        assertFalse(publicV6.isPrivateOrLocal())
    }
}
