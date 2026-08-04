# Drone Camera

Yocto recipe providing the ROS 2 launch configuration and systemd service
for the drone's two CSI cameras, using [`camera_ros`](https://github.com/christianrauch/camera_ros)
(libcamera-based). `camera_ros` exposes every libcamera control the sensor
supports (focus, exposure, gain, white balance, ...) as a live ROS 2
parameter, so both cameras can be tuned at runtime without restarting
anything.

## Hardware

| Port | Sensor | Module | Autofocus |
|---|---|---|---|
| `cam0` | imx708 | Raspberry Pi Camera Module 3 | Yes (AfMode/LensPosition) |
| `cam1` | imx477 | Raspberry Pi HQ Camera | No - fixed lens, focus via the physical ring |

Device tree overlays are set per machine in
`layers/meta-drone/conf/machine/drone-rpi5.conf` and `drone-cm5.conf`
(`dtoverlay=imx708,cam0` / `dtoverlay=imx477,cam1`).

libcamera itself is built with the `rpi/pisp` pipeline/IPA via
`layers/meta-drone/recipes-multimedia/libcamera/libcamera_%.bbappend` -
meta-raspberrypi's own bbappend only builds `rpi/vc4` (Pi3/Pi4 VideoCore
ISP), which does not exist on Pi5/CM5 (PiSP). Without this override no
frames would come off either sensor.

## Location

```
layers/meta-drone/recipes-ros/drone-camera/
├── drone-camera_0.1.bb
└── files/
    ├── camera.launch.py
    └── camera.service
```

## Enabling the recipe

Add to `drone-image.bb`:

```bitbake
IMAGE_INSTALL += "drone-camera"
```

## Service

Both camera nodes are managed by one systemd unit and start automatically
on boot.

```bash
systemctl status camera
journalctl -u camera -f
```

## Topics

Each camera publishes under its own namespace:

* `/camera0/image_raw`, `/camera0/camera_info` (imx708)
* `/camera1/image_raw`, `/camera1/camera_info` (imx477)

`compressed-image-transport` is installed, so `image_transport`-aware
subscribers (e.g. `rqt_image_view`, Foxglove) can also pick up
`/camera0/image_raw/compressed` etc. without any extra config.

## Controlling focus & exposure at runtime

All libcamera controls the currently opened sensor supports become ROS 2
parameters on the corresponding node. List them with:

```bash
source /etc/profile.d/ros2.sh
ros2 param list /camera0
```

Examples for `camera0` (imx708, autofocus):

```bash
# Continuous autofocus (default)
ros2 param set /camera0 AfMode continuous

# Manual focus at a fixed lens position (dioptres, 0 = infinity)
ros2 param set /camera0 AfMode manual
ros2 param set /camera0 LensPosition 2.0

# One-shot autofocus trigger
ros2 param set /camera0 AfMode auto
ros2 param set /camera0 AfTrigger start
```

Exposure/gain (both cameras):

```bash
# Manual exposure
ros2 param set /camera1 AeEnable false
ros2 param set /camera1 ExposureTime 20000   # microseconds
ros2 param set /camera1 AnalogueGain 4.0

# Back to auto exposure
ros2 param set /camera1 AeEnable true
```

Exact control names/ranges depend on the sensor and are only registered
once the node has opened the camera - if a `ros2 param set` fails with
"parameter not declared", check `ros2 param list` on that node first.

## Camera index / id mismatch

`camera.launch.py` selects cameras by libcamera index (`cam0_id:=0`,
`cam1_id:=1`, matching enumeration order). If the wrong sensor comes up on
the wrong topic, list the detected cameras and their ids/indices:

```bash
rpicam-hello --list-cameras
```

(`rpicam-hello` is available when the image is built with the `dev.yml`
kas feature, which installs `libcamera-apps`.) Override the launch
arguments in `files/camera.service` accordingly, e.g.
`cam0_id:=<id> cam1_id:=<id>`.

## Troubleshooting

If the service fails to start with "executable not found", verify the
executable name shipped by the installed `camera_ros` version - it may
change between releases:

```bash
source /etc/profile.d/ros2.sh
ros2 pkg executables camera_ros
```

Update `executable='camera_node'` in `files/camera.launch.py` if it differs.

## Camera calibration

`camera_ros` publishes an uncalibrated `CameraInfo` by default. Once you've
run the standard ROS `camera_calibration` tool and have a calibration YAML
per camera, point the node at it via the `camera_info_url` parameter (add
to the relevant `Node(...)` block in `camera.launch.py`), e.g.
`file:///config/ros/camera0_calibration.yaml` - `/config` is the
persistent partition already used for `ardupilot_params.yaml`, so a
calibration file placed there survives a config-bundle re-deploy.

## Directory Structure

```text
recipes-ros/drone-camera/
├── drone-camera_0.1.bb
├── files
│   ├── camera.launch.py
│   └── camera.service
└── README.md
```
