# meta-raspberrypi's own bbappend (dynamic-layers/multimedia-layer) forces
# "rpi/vc4" for all :rpi machines. vc4 is the old Pi3/Pi4 VideoCore ISP
# pipeline; Pi5 and CM5 have no VC4 ISP for the camera path at all - they use
# the new PiSP ("rpi/pisp"). Without this override, imx708/imx477 never
# produce frames on drone-rpi5 / drone-cm5 (MACHINEOVERRIDES adds
# "raspberrypi5" for both, see raspberrypi-cm5-io-board.conf/raspberrypi5.conf).
#
# This layer is parsed after meta-raspberrypi's bbappend (BBFILE_PRIORITY
# meta-drone=10 > raspberrypi=9), so this plain reassignment wins.
#
# 3rd comma-separated field ("libpisp") adds it as a build dependency only
# while this PACKAGECONFIG is active - rpi/pisp needs libpisp
# (github.com/raspberrypi/libpisp, packaged in
# recipes-multimedia/libpisp/libpisp_1.6.0.bb in this layer, since no
# upstream OE/meta-raspberrypi/meta-ros layer ships it yet).
PACKAGECONFIG[raspberrypi] = "-Dpipelines=rpi/pisp -Dipas=rpi/pisp -Dcpp_args=-Wno-unaligned-access,,libpisp"
