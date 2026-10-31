package com.tajemniktv.tajos.calendar

import kotlin.test.*

class InetAddressParserTest {
    @Test fun malformedAddressesAreRejected() {
        for (host in listOf(
            "256.0.0.1",
            "1.2.3",
            "1.2.3.4.5",
            "not.an.ip",
            "",
            "g::1",
            "1ffff::1",
            "not:an:ipv6:at:all",
            "1:2:3:4:5:6:7:8:9:10::",
            "1::2::3",
            ":::",
            "1:::2",
            ":1:2:3:4:5:6:7",
            "1:2:3:4:5:6:7:",
            "192.168.01.1",
            "01.0.0.0",
            "192.168.1.00",
            "12345::1",
            "1::g",
            "-1::1",
            "+1::1",
            "1.1.1.01",
            "1.1.1.-1",
            "999999999999999999999999.0.0.1",
            "256.1.1.1",
            "1.1.1.x",
            "1.1.1. 1",
            "1.1.1.",
            ".1.1.1",
            "1.1.1.1.1",
            "1.1.1.00",
            "1.1.1",
            "...",
            "1..1.1",
            "1.1.1.1a",
            "a1.1.1.1",
            "::G",
            "::1::",
            "1:2:3:4:5:6:7:8:9",
            "1:2:3:4:5:6:7:8::",
            "::1:2:3:4:5:6:7:8:9:10",
            "1:2:3:4:5:6:7:8:9::",
            "1::2:3:4:5:6:7:8:9",
            "1:2:3:4:5:6:7:8:9:10",
            "1:2:3:4:5:6:7::9",
            "1::2:3:4:5:6:7:8",
            "10000::1",
            "1:2:3:4:5:6:7:x",
            "::x",
            "::12345",
            "::1ffff",
            "1:2:3:4:5:6:7:8:9:10:11",
            "12345::",
            "1:2:3:4:5:6:7:8::1",
            "0:0:0:0:0:0:0:0:0",
            "1:2:3::4:5:6:7:8:9",
            "1:2:3:4::5:6:7:8",
            "2001:db8:[:1]",
            "   ",
            "not an ip",
            "[[2001:db8::1]]"
        )) assertNull(parseIpAddress(host), "host=$host")
    }

    @Test fun validExtremesAndCompressedAddressesParse() {
        for (host in listOf("0.0.0.0", "255.255.255.255", "ffff:ffff:ffff:ffff:ffff:ffff:ffff:ffff",
            "0:0:0:0:0:0:0:0", "::1", "1::", "::", "2001:db8::1")) assertNotNull(parseIpAddress(host), host)
        assertEquals(IpAddress.Ipv4(0xC0A80101L), parseIpAddress("192.168.1.1"))
    }

    @Test fun whitespaceAndBoundaryBracketsPreserveTheParsedValue() {
        for ((clean, variants) in listOf(
            "1.2.3.4" to listOf("  1.2.3.4  "),
            "192.168.1.1" to listOf("[192.168.1.1]", "  192.168.1.1  "),
            "::1" to listOf("[::1]", "  [::1]  "),
            "2001:db8::1" to listOf("[2001:db8::1]", "  2001:db8::1  ", "  [2001:db8::1]  ",
                "\t[2001:db8::1]\n", "[2001:db8::1", "2001:db8::1]", " [ 2001:db8::1 ] "),
        )) {
            val expected = assertNotNull(parseIpAddress(clean), clean)
            for (variant in variants) assertEquals(expected, parseIpAddress(variant), variant)
        }
    }

    @Test
    fun testIpv6Equality() {
        val ipv6A = parseIpAddress("2001:db8::1")
        val ipv6B = parseIpAddress("2001:db8:0:0:0:0:0:1")
        assertEquals(ipv6A, ipv6B)
        assertEquals(ipv6A!!.hashCode(), ipv6B!!.hashCode())
    }
}
