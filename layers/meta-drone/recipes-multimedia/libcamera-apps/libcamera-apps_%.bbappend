# meta-raspberrypi's libcamera-apps (1.4.2, pinned SRCREV from 2024) still
# reads the boolean libcamera::controls::AeLocked. The libcamera version
# actually built in this distro (meta-ros-common's libcamera_0.5.2.bb, SRCREV
# aa0a91c48ddb38c302390d5c4899cb9e093ddd24) is newer and replaced it with a
# tri-state AeState enum (AeStateIdle/AeStateSearching/AeStateConverged) - see
# libcamera/control_ids.h. Without this, do_compile fails with "'AeLocked' is
# not a member of 'libcamera::controls'". Map the old boolean field onto
# AeState == AeStateConverged, matching upstream's later fix for this same
# libcamera API migration.
do_configure:prepend() {
    sed -i \
        -e 's/auto ae = ctrls.get(libcamera::controls::AeLocked);/auto ae = ctrls.get(libcamera::controls::AeState);/' \
        -e 's/aelock = \*ae;/aelock = (*ae == libcamera::controls::AeStateConverged);/' \
        ${S}/core/frame_info.hpp
}
