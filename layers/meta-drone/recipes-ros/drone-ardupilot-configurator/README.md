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
    └── ardupilot_configurator_params.yaml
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

The launch file (`ardupilot_configurator.launch.py`) declares two arguments:
`node_config` (this node's own parameters: `ignore_params`,
`auto_apply_configuration`, `ardupilot_config`) and `ardupilot_config` (a
single-key override for the FC parameter YAML path). `ardupilot-configurator.service`
points `node_config` at the persistent `/config` partition:

```ini
ExecStart=/bin/bash -c '\
    source /etc/profile.d/ros2.sh && \
    ros2 launch ardupilot_configurator ardupilot_configurator.launch.py \
        node_config:=/config/ros/ardupilot_configurator_params.yaml'
```

`/config/ros/ardupilot_configurator_params.yaml` is seeded by this recipe's
own `files/ardupilot_configurator_params.yaml`, pulled into
`drone-config-bundle.bb` / `drone-full-bundle.bb` via `FILESEXTRAPATHS`
(see `recipes-core/bundles/README.md`) rather than duplicated there, with
drone-specific values:

| Parameter | Value | Description |
|---|---|---|
| `ardupilot_config` | `/config/ros/ardupilot_params.yaml` | Desired-parameter YAML, read from the persistent `/config` partition |
| `auto_apply_configuration` | `false` | Differences are only logged on boot, never auto-written to the FC. Apply explicitly via the `~/apply_config` service (refuses while armed) |
| `ignore_params` | see upstream example | Noisy/volatile ArduPilot params excluded from comparison |

Without the `node_config` override, `ardupilot_configurator.launch.py` falls
back to the package's own installed `config/params.yaml` — upstream's example
values, not the drone-specific ones above. `ardupilot-configurator.service`
always passes the override, so this only matters when running `ros2 launch`
manually on a system where `/config` hasn't been provisioned yet.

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
bundle. The same applies to `node_config` edits: change
`files/ardupilot_configurator_params.yaml` in this recipe and rebuild,
rather than editing the file live on `/config`.

## Pinning SRCREV

Currently set to `${AUTOREV}` (always latest `main`). Pin to a specific commit
for reproducible builds:

```bitbake
SRCREV = "abc1234..."
```
