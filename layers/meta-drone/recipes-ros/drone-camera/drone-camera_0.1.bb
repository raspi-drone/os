SUMMARY = "Camera launch configuration for Drone OS"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

inherit allarch

SRC_URI = " \
    file://camera.launch.py \
    file://camera.service \
"

RDEPENDS:${PN} = " \
    camera-ros \
    compressed-image-transport \
    ros2launch \
    launch \
    launch-ros \
"

do_install() {
    install -d ${D}/opt/ros/jazzy/share/drone_camera/launch
    install -m 0644 ${WORKDIR}/camera.launch.py \
        ${D}/opt/ros/jazzy/share/drone_camera/launch/camera.launch.py

    install -d ${D}/opt/ros/jazzy/share/ament_index/resource_index/packages
    touch ${D}/opt/ros/jazzy/share/ament_index/resource_index/packages/drone_camera

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/camera.service \
        ${D}${systemd_system_unitdir}/camera.service
}

inherit systemd

SYSTEMD_SERVICE:${PN} = "camera.service"
SYSTEMD_AUTO_ENABLE:${PN} = "enable"

FILES:${PN} = " \
    /opt/ros/jazzy/share/drone_camera \
    /opt/ros/jazzy/share/ament_index/resource_index/packages/drone_camera \
    ${systemd_system_unitdir}/camera.service \
"
