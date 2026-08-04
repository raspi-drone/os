from launch import LaunchDescription
from launch.actions import DeclareLaunchArgument
from launch.conditions import IfCondition
from launch.substitutions import LaunchConfiguration
from launch_ros.actions import Node


def generate_launch_description():
    return LaunchDescription([
        DeclareLaunchArgument('cam0_id', default_value='0',
                              description='libcamera index/id for cam0 (imx708, Camera Module 3)'),
        DeclareLaunchArgument('cam1_id', default_value='1',
                              description='libcamera index/id for cam1 (imx477, HQ Camera)'),
        DeclareLaunchArgument('cam0_enabled', default_value='true'),
        DeclareLaunchArgument('cam1_enabled', default_value='true'),

        # cam0: imx708 / Camera Module 3 - has autofocus (AfMode, LensPosition, ...).
        # Publishes sensor_msgs/Image on /camera0/image_raw and
        # sensor_msgs/CameraInfo on /camera0/camera_info. All libcamera
        # controls the sensor supports (AfMode, LensPosition, ExposureTime,
        # AnalogueGain, AeEnable, ...) are exposed as ROS parameters at
        # runtime - see README.md for `ros2 param set` examples.
        Node(
            package='camera_ros',
            executable='camera_node',
            name='camera0',
            namespace='camera0',
            parameters=[{
                'camera': LaunchConfiguration('cam0_id'),
            }],
            output='screen',
            respawn=True,
            respawn_delay=2.0,
            condition=IfCondition(LaunchConfiguration('cam0_enabled')),
        ),

        # cam1: imx477 / HQ Camera - fixed/manual-ring lens, no AfMode/LensPosition
        # controls (no autofocus motor). Exposure/gain/AWB controls still apply.
        Node(
            package='camera_ros',
            executable='camera_node',
            name='camera1',
            namespace='camera1',
            parameters=[{
                'camera': LaunchConfiguration('cam1_id'),
            }],
            output='screen',
            respawn=True,
            respawn_delay=2.0,
            condition=IfCondition(LaunchConfiguration('cam1_enabled')),
        ),
    ])
