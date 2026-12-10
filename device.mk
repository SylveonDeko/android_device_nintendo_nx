#
# Copyright (C) 2018 The LineageOS Project
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

TARGET_TEGRA_VARIANT    ?= common

TARGET_KERNEL_VERSION ?= mainline
TARGET_AUDIO_HAL      ?= mainline
TARGET_BLUETOOTH_HAL  ?= mainline
TARGET_HEALTH_HAL     ?= mainline
TARGET_LIGHT_HAL      ?= tegra
TARGET_SENSORS_HAL    ?= iio
TARGET_MINIGBM_PLATFORM ?= gbm_mesa
TARGET_HAS_VIBRATOR   := true

TARGET_ATV_FORCE_1080_SCALING := false
TARGET_AUDIO_MAINLINE_UCM_PROFILES := nx tegra-hda

PRODUCT_COPY_FILES += \
    device/nintendo/nx/initfiles/ack.rc:$(TARGET_COPY_OUT_VENDOR)/etc/init/ack.rc

include device/nvidia/t210-common/t210.mk

# Properties
include device/nintendo/nx/properties.mk

ifeq ($(PRODUCT_IS_ATV),true)
PRODUCT_CHARACTERISTICS   := tv
else
PRODUCT_CHARACTERISTICS   := tablet
endif

PRODUCT_OTA_ENFORCE_VINTF_KERNEL_REQUIREMENTS := false

$(call inherit-product, frameworks/native/build/tablet-7in-xhdpi-2048-dalvik-heap.mk)

PRODUCT_USE_DYNAMIC_PARTITIONS := true

include device/nintendo/nx/vendor/nx-vendor.mk

# Overlays
DEVICE_PACKAGE_OVERLAYS += \
    device/nintendo/nx/overlay/common
ifneq ($(PRODUCT_IS_ATV),true)
DEVICE_PACKAGE_OVERLAYS += \
    device/nintendo/nx/overlay/tablet
endif

PRODUCT_PACKAGES += \
    FrameworksResFricOverlay \
    FrameworksResValiOverlay

# Soong namespaces
PRODUCT_SOONG_NAMESPACES += device/nintendo/nx

# Init related
PRODUCT_PACKAGES += \
    fstab.nx \
    fstab.nx.ramdisk \
    init.fric.rc \
    init.loki_foster_e_common.rc \
    init.nx.rc \
    init.recovery.nx.rc \
    init.sensors.nx.rc \
    init.vali.rc

ifeq ($(TARGET_POWER_HAL),perfmgr-lineage)
PRODUCT_PACKAGES += \
    powerhint.nouveau.json \
    powerhint.t210b01.json \
    powerhint.t210b01.nouveau.json
endif

# Permissions
PRODUCT_COPY_FILES += \
    frameworks/native/data/etc/android.hardware.audio.low_latency.xml:$(TARGET_COPY_OUT_VENDOR)/etc/permissions/android.hardware.audio.low_latency.xml \
    frameworks/native/data/etc/android.hardware.ethernet.xml:$(TARGET_COPY_OUT_VENDOR)/etc/permissions/android.hardware.ethernet.xml \
    frameworks/native/data/etc/android.hardware.touchscreen.multitouch.jazzhand.xml:system/etc/permissions/android.hardware.touchscreen.multitouch.jazzhand.xml
ifneq ($(PRODUCT_IS_ATV),true)
PRODUCT_COPY_FILES += \
    frameworks/native/data/etc/android.software.device_admin.xml:$(TARGET_COPY_OUT_VENDOR)/etc/permissions/android.software.device_admin.xml \
    frameworks/native/data/etc/android.software.managed_users.xml:$(TARGET_COPY_OUT_VENDOR)/etc/permissions/android.software.managed_users.xml \
    frameworks/native/data/etc/handheld_core_hardware.xml:system/etc/permissions/handheld_core_hardware.xml \
    frameworks/native/data/etc/tablet_core_hardware.xml:system/etc/permissions/tablet_core_hardware.xml
endif

# Audio
ifeq ($(TARGET_AUDIO_HAL),baylibre)
PRODUCT_COPY_FILES += \
    device/nvidia/tegra-common/audio/primary_audio_policy_configuration.xml:$(TARGET_COPY_OUT_VENDOR)/etc/primary_audio_policy_configuration.xml
endif

PRODUCT_PACKAGES += \
    tinymix2  \
    tinypcminfo2  \
    tinyplay2  \
    tinycap2 \

# CEC
# PRODUCT_COPY_FILES := $(filter-out frameworks/native/data/etc/android.hardware.hdmi.cec.xml%android.hardware.hdmi.cec.xml,$(PRODUCT_COPY_FILES))

# PRODUCT_COPY_FILES += \
#     frameworks/native/data/etc/android.hardware.hdmi.cec.xml:$(TARGET_COPY_OUT_VENDOR)/etc/staging/android.hardware.hdmi.cec.xml

# PRODUCT_PACKAGES += \
#     nx_cec.rc \
#     cec_disable.xml

# Device Settings
PRODUCT_PACKAGES += \
    DeviceSettingsNX

# DocumentsUI
# We are the exception, being an ATV device with touch
PRODUCT_PACKAGES += \
    DocumentsUI

# Fingerprint
PRODUCT_BUILD_PROP_OVERRIDES += \
    BuildFingerprint=NVIDIA/nx/nx:11/RQ1A.210105.003/7825230_4040.2147:user/release-keys

# GMS
ifeq ($(WITH_GMS),true)
WITH_GMS_COMMS_SUITE := false
endif

# Input
PRODUCT_PACKAGES += \
    excluded-input-devices.xml

# Joycons
PRODUCT_PACKAGES += \
    android.hardware.nintendo.joycond-service \
    jc_setup

# Keylayouts
PRODUCT_PACKAGES += \
    gpio-keys.kl \
    Vendor_057e_Product_2006.kl \
    Vendor_057e_Product_2007.kl \
    Vendor_057e_Product_2009.kl \
    Vendor_057e_Product_200e.kl \
    Vendor_057e_Product_2006.idc \
    Vendor_057e_Product_2007.idc \
    Vendor_057e_Product_2009.idc \
    Vendor_057e_Product_200e.idc

# Loadable kernel modules
PRODUCT_PACKAGES += \
    lkm_loader

PRODUCT_COPY_FILES += \
    device/nvidia/tegra-common/initfiles/init.lkm.rc:$(TARGET_COPY_OUT_VENDOR)/etc/init/hw/init.lkm.rc

PRODUCT_COPY_FILES += \
    device/nintendo/nx/initfiles/lkm.rc:$(TARGET_COPY_OUT_VENDOR)/etc/init/lkm.rc

# Partitions
$(call inherit-product, $(SRC_TARGET_DIR)/product/non_ab_device.mk)

# Recovery
PRODUCT_SYSTEM_DEFAULT_PROPERTIES += persist.vendor.recovery_update=true

# Shipping API
PRODUCT_SHIPPING_API_LEVEL := 37

# Sensors
PRODUCT_COPY_FILES += \
    device/nintendo/nx/sensors/sensors.conf:$(TARGET_COPY_OUT_VENDOR)/etc/sensors/sensors.conf \
    frameworks/native/data/etc/android.hardware.sensor.accelerometer.xml:$(TARGET_COPY_OUT_VENDOR)/etc/permissions/android.hardware.sensor.accelerometer.xml \
    frameworks/native/data/etc/android.hardware.sensor.gyroscope.xml:$(TARGET_COPY_OUT_VENDOR)/etc/permissions/android.hardware.sensor.gyroscope.xml \
    frameworks/native/data/etc/android.hardware.sensor.light.xml:$(TARGET_COPY_OUT_VENDOR)/etc/permissions/android.hardware.sensor.light.xml

# Thermal
PRODUCT_COPY_FILES += \
    device/nintendo/nx/thermal/thermalhal.nx.xml:$(TARGET_COPY_OUT_VENDOR)/etc/thermalhal.nx.xml

# WiFi
PRODUCT_PACKAGES += \
    WifiOverlay
