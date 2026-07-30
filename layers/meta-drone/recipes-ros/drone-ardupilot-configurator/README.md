# Drone ArduPilot-Configurator

Yocto recipe for the [ardupilot-configurator](https://github.com/raspi-drone/ardupilot-configurator)
ROS 2 node. Keeps the ArduPilot flight controller's parameters in sync with a
YAML file, using MAVROS as the bridge. See the
[upstream README](https://github.com/raspi-drone/ardupilot-configurator#readme)
for the full parameter/service reference.

## Location

```
layers/meta-drone/recipes-ros/drone-ardupilot-configurator/
├── drone-ardupilot-configurator_0.1.bb
└── files/
    ├── ardupilot-configurator.service
    └── params.yaml
```

## Enabling the recipe

Added to `drone-image.bb`:

```bitbake
IMAGE_INSTALL += "drone-ardupilot-configurator"
```

## Service

The node is managed by systemd, ordered after `mavros.service`, and starts
automatically on boot.

```bash
systemctl status ardupilot-configurator
journalctl -u ardupilot-configurator -f
```

## Config

`files/params.yaml` overrides the upstream package default
(`config/params.yaml`) at install time with drone-specific values:

| Parameter | Value | Description |
|---|---|---|
| `ardupilot_config` | `/config/ros/ardupilot_params.yaml` | Desired-parameter YAML, read from the persistent `/config` partition |
| `auto_apply_configuration` | `false` | Differences are only logged on boot, never auto-written to the FC. Apply explicitly via the `~/apply_config` service (refuses while armed) |
| `ignore_params` | see upstream example | Noisy/volatile ArduPilot params excluded from comparison |

```bash
# Snapshot current FC parameters to /config/ros/ardupilot_params.yaml
ros2 service call /ardupilot_configurator/save_params std_srvs/srv/Trigger

# Apply the desired configuration to the FC (vehicle must be disarmed)
ros2 service call /ardupilot_configurator/apply_config std_srvs/srv/Trigger
```

### `/config` partition caveat

`drone-config-bundle.bb` / `drone-full-bundle.bb` reformat the entire
`/config` partition on every config-bundle install (see
`recipes-core/bundles/README.md`). A parameter snapshot written live via
`~/save_params` is **not** automatically picked up by the bundle recipes —
if you want a saved snapshot to survive a future config-bundle deploy or a
factory re-provision, copy it back into
`recipes-core/bundles/files/ros/ardupilot_params.yaml` and rebuild the
bundle.

## Pinning SRCREV

Currently set to `${AUTOREV}` (always latest `main`). Pin to a specific commit
for reproducible builds:

```bitbake
SRCREV = "abc1234..."
```
