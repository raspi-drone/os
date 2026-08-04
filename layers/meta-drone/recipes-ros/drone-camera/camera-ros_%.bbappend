# camera-ros's CMakeLists.txt does find_package(PkgConfig REQUIRED) to
# locate libcamera via its .pc file (libcamera is a meson project and ships
# no CMake config, only pkg-config). The superflore-generated DEPENDS list
# (derived from package.xml/rosdep) doesn't capture this native build tool,
# so Yocto's isolated native sysroot has no pkg-config binary and
# do_configure fails with "Could NOT find PkgConfig (missing:
# PKG_CONFIG_EXECUTABLE)".
inherit pkgconfig
DEPENDS += "pkgconfig-native"

# camera_ros builds with -Werror. CameraNode.cpp includes OpenCV headers
# (cv_bridge), and OpenCV 4.9's own headers (opencv2/core/mat.inl.hpp) trigger
# -Wdeprecated-enum-enum-conversion on GCC 13 (enum+enum arithmetic in
# _InputArray/_OutputArray/Mat constructors) - a benign warning from
# third-party vendored headers, not from camera_ros's own code (same class of
# issue as the -Werror fix in drone-foxglove-bridge's bbappends). Without
# this, do_compile fails with "all warnings being treated as errors".
do_configure:prepend() {
    sed -i \
        -e 's/add_compile_options(-Wall -Wextra -Wpedantic -Werror)/add_compile_options(-Wall -Wextra -Wpedantic -Werror -Wno-deprecated-enum-enum-conversion)/' \
        ${S}/CMakeLists.txt
}
