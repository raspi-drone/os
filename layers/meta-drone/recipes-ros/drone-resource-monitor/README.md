# Drone Resource-Monitor

Yocto recipe for the [resource-monitor](https://github.com/raspi-drone/resource-monitor)
ROS 2 node. Publishes system resource metrics as `diagnostic_msgs/DiagnosticArray`
on `/diagnostics/rpi`. See the [upstream README](https://github.com/raspi-drone/resource-monitor#readme)
for details on topics, message layout and thresholds.

## Location

```
layers/meta-drone/recipes-ros/drone-resource-monitor/
├── drone-resource-monitor_0.1.bb
└── files/
    ├── resource-monitor.service
    └── resource_monitor_params.yaml
```

## Enabling the recipe

Add to `drone-image.bb`:

```bitbake
IMAGE_INSTALL += "drone-resource-monitor"
```

## Service

The node is managed by systemd and starts automatically on boot.

```bash
systemctl status resource-monitor
journalctl -u resource-monitor -f
```

### Config

The launch file (`resource_monitor.launch.py`) declares a single `params_file`
argument. `resource-monitor.service` points it at the persistent `/config`
partition, mirroring `drone-ardupilot-configurator`:

```ini
ExecStart=/bin/bash -c '\
    source /etc/profile.d/ros2.sh && \
    ros2 launch resource_monitor resource_monitor.launch.py \
        params_file:=/config/ros/resource_monitor_params.yaml'
```

`/config/ros/resource_monitor_params.yaml` is seeded by this recipe's own
`files/resource_monitor_params.yaml`, pulled into
`drone-config-bundle.bb` / `drone-full-bundle.bb` via `FILESEXTRAPATHS`
(see `recipes-core/bundles/README.md`) rather than duplicated there, with
drone-specific values:

| Parameter | Value | Description |
|---|---|---|
| `disk_device` | `mmcblk0` | Block device to monitor |
| `network_interface` | `wwan0` | Network interface to monitor (cellular modem, see `drone-modem`/`drone-wifi`) |
| `update_rate` | `1.0` | Publish interval in seconds |
| `modem_id` | `"0"` | ModemManager modem index (`mmcli -m 0`) |
| `metrics` / per-metric thresholds | see upstream example | Warning/error thresholds for each monitored metric |

Without the `params_file` override, `resource_monitor.launch.py` falls back
to the package's own installed `config/params.yaml` — upstream's example
values, not the drone-specific ones above. `resource-monitor.service` always
passes the override, so this only matters when running `ros2 launch`
manually on a system where `/config` hasn't been provisioned yet.

### `/config` partition caveat

`drone-config-bundle.bb` / `drone-full-bundle.bb` reformat the entire
`/config` partition on every config-bundle install (see
`recipes-core/bundles/README.md`). If you need drone-specific values here
that differ from the defaults, edit `files/resource_monitor_params.yaml` in
this recipe and rebuild the bundle — editing the file live on `/config` will
not survive the next config-bundle deploy.

## udev

The recipe installs `/etc/udev/rules.d/99-vcio.rules` to grant access to
`/dev/vcio`, which is required for reading the RPi5 CPU throttle state via `vcgencmd`:

```
KERNEL=="vcio", MODE="0666"
```

## Pinning SRCREV

Currently set to `${AUTOREV}` (always latest `main`). Pin to a specific commit
for reproducible builds:

```bitbake
SRCREV = "abc1234..."
```