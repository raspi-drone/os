SUMMARY = "Configuration/control library for the Raspberry Pi 5 PiSP image signal processor"
HOMEPAGE = "https://github.com/raspberrypi/libpisp"
LICENSE = "BSD-2-Clause"
LIC_FILES_CHKSUM = "file://LICENSES/BSD-2-Clause.txt;md5=3417a46e992fdf62e5759fba9baef7a7"

# Not packaged by meta-raspberrypi/meta-openembedded/meta-ros. Required by
# libcamera's "rpi/pisp" pipeline (Pi5/CM5 ISP) - without it, libcamera's
# meson do_configure fails trying to auto-download libpisp as a wrap
# subproject, which Yocto's network-sandboxed do_configure blocks.
SRC_URI = "git://github.com/raspberrypi/libpisp.git;protocol=https;branch=main"
SRCREV = "145ecb34af5a129a43b9a084f290c2b77d73e1c3"

S = "${WORKDIR}/git"

DEPENDS = "nlohmann-json"

inherit meson pkgconfig

EXTRA_OEMESON = " \
    -Dlogging=disabled \
    -Dexamples=false \
    -Dgstreamer=disabled \
"
