FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI += " \
    file://nftables.conf \
    file://nftables-dev.conf \
    file://nftables.service \
"

inherit systemd

SYSTEMD_SERVICE:${PN} = "nftables.service"
SYSTEMD_AUTO_ENABLE:${PN} = "enable"

# Set to "1" (see kas/features/dev.yml) to also allow SSH from the local
# LAN/WiFi, not just wg0. Never enable this for production images.
DRONE_DEV_FIREWALL ??= "0"

do_install:append() {
    if [ "${DRONE_DEV_FIREWALL}" = "1" ]; then
        install -m 0644 ${WORKDIR}/nftables-dev.conf ${D}${sysconfdir}/nftables.conf
    else
        install -m 0644 ${WORKDIR}/nftables.conf ${D}${sysconfdir}/nftables.conf
    fi

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/nftables.service \
        ${D}${systemd_system_unitdir}/nftables.service
}

FILES:${PN} += " \
    ${sysconfdir}/nftables.conf \
    ${systemd_system_unitdir}/nftables.service \
"

CONFFILES:${PN} += "${sysconfdir}/nftables.conf"