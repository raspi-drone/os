SUMMARY = "ArduPilot flight-controller parameter sync node for Drone OS"
HOMEPAGE = "https://github.com/raspi-drone/ardupilot-configurator"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

inherit ros_distro_jazzy
inherit ros_ament_python

ROS_BPN = "ardupilot_configurator"

SRC_URI = " \
    git://github.com/raspi-drone/ardupilot-configurator.git;protocol=https;branch=main \
    file://ardupilot-configurator.service \
    file://params.yaml \
"

# SRCREV = "abc1234..."
SRCREV = "${AUTOREV}"
PV = "0.1+git${SRCPV}"

S = "${WORKDIR}/git/src/ardupilot_configurator"

RDEPENDS:${PN} += " \
    python3 \
    python3-pyyaml \
    rclpy \
    ros2launch \
    launch \
    launch-ros \
    mavros \
    mavros-msgs \
    std-srvs \
"

do_install:append() {
    # Drone-specific defaults (auto_apply_configuration=false, ardupilot_config
    # pointed at the persistent /config partition) instead of upstream's example.
    install -m 0644 ${WORKDIR}/params.yaml \
        ${D}/opt/ros/jazzy/share/ardupilot_configurator/config/params.yaml

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/ardupilot-configurator.service \
        ${D}${systemd_system_unitdir}/ardupilot-configurator.service
}

inherit systemd

SYSTEMD_SERVICE:${PN} = "ardupilot-configurator.service"
SYSTEMD_AUTO_ENABLE:${PN} = "enable"

FILES:${PN} += " \
    ${systemd_system_unitdir}/ardupilot-configurator.service \
    /opt/ros/jazzy/lib/python3.12/site-packages/ardupilot_configurator \
    /opt/ros/jazzy/lib/python3.12/site-packages/ardupilot_configurator-*.egg-info \
    /opt/ros/jazzy/lib/ardupilot_configurator \
    /opt/ros/jazzy/share/ament_index/resource_index/packages/ardupilot_configurator \
    /opt/ros/jazzy/share/ardupilot_configurator \
"
