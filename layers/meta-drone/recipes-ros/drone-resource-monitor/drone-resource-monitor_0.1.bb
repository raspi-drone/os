SUMMARY = "ROS 2 resource monitor node for Drone OS"
HOMEPAGE = "https://github.com/raspi-drone/resource-monitor"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

inherit ros_distro_jazzy
inherit ros_ament_python

ROS_BPN = "resource_monitor"

SRC_URI = " \
    git://github.com/raspi-drone/resource-monitor.git;protocol=https;branch=main \
    file://resource-monitor.service \
"

# SRCREV = "abc1234..."
SRCREV = "${AUTOREV}"
PV = "0.1+git${SRCPV}"

S = "${WORKDIR}/git/src/resource_monitor"

RDEPENDS:${PN} += " \
    python3 \
    python3-psutil \
    rclpy \
    ros2launch \
    launch \
    launch-ros \
    diagnostic-msgs \
"

do_install:append() {
    install -d ${D}${sysconfdir}/udev/rules.d
    echo 'KERNEL=="vcio", MODE="0666"' \
        > ${D}${sysconfdir}/udev/rules.d/99-vcio.rules

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/resource-monitor.service \
        ${D}${systemd_system_unitdir}/resource-monitor.service
}

inherit systemd

SYSTEMD_SERVICE:${PN} = "resource-monitor.service"
SYSTEMD_AUTO_ENABLE:${PN} = "enable"

FILES:${PN} += " \
    ${sysconfdir}/udev/rules.d/99-vcio.rules \
    ${systemd_system_unitdir}/resource-monitor.service \
    /opt/ros/jazzy/lib/python3.12/site-packages/resource_monitor \
    /opt/ros/jazzy/lib/python3.12/site-packages/resource_monitor-*.egg-info \
    /opt/ros/jazzy/lib/resource_monitor \
    /opt/ros/jazzy/share/ament_index/resource_index/packages/resource_monitor \
    /opt/ros/jazzy/share/resource_monitor \
"