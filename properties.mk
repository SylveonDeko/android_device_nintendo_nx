# AV
PRODUCT_PROPERTY_OVERRIDES += \
    persist.sys.media.avsync=true

# Audio
ifeq ($(TARGET_AUDIO_HAL),mainline)
PRODUCT_PROPERTY_OVERRIDES += \
    vendor.audio.mainline.card.0.rates=48000 \
    vendor.audio.mainline.card.0.bits=16
else ifeq ($(TARGET_AUDIO_HAL),baylibre)
PRODUCT_PROPERTY_OVERRIDES += \
    ro.vendor.audio.primary.device=3
endif

# Charger
PRODUCT_SYSTEM_PROPERTY_OVERRIDES += \
    persist.sys.NV_ECO.IF.CHARGING=false

# Display Mirroring Dialog
PRODUCT_SYSTEM_EXT_PROPERTIES += \
    persist.sysui.disable_mirroring_confirmation_dialog=true

# GMS
PRODUCT_SYSTEM_EXT_PROPERTIES += \
    atv.setup.bt_remote_pairing=false


# Health
PRODUCT_VENDOR_PROPERTIES += \
    ro.vendor.health.periodic_chores_interval_fast=-1 \
    ro.vendor.health.periodic_chores_interval_slow=-1

# Graphics
PRODUCT_VENDOR_PROPERTIES += \
    debug.renderengine.backend=skiavkthreaded

# Lights
PRODUCT_VENDOR_PROPERTIES += \
    ro.vendor.light.notification_led=:player-5

PRODUCT_VENDOR_PROPERTIES += \
    vendor.vibrator.band_gain_node=device/rumble_band_gain \
    vendor.vibrator.device_names=Serial,Lite \
    vendor.vibrator.effect.click.duration_ms=12 \
    vendor.vibrator.effect.double_click.duration_ms=60 \
    vendor.vibrator.effect.heavy_click.duration_ms=20 \
    vendor.vibrator.effect.pop.duration_ms=8 \
    vendor.vibrator.effect.texture_tick.duration_ms=6 \
    vendor.vibrator.effect.thud.duration_ms=40 \
    vendor.vibrator.effect.tick.duration_ms=8 \
    vendor.vibrator.frequency_node=device/rumble_frequency \
    vendor.vibrator.frequency_map=41:0.3,80:0.8,160:1.5,240:1.1,320:1.3,480:0.8,640:0.5,1000:0.3,1252:0.2 \
    vendor.vibrator.resonant_frequency_hz=160 \
    vendor.vibrator.click_frequency_hz=320 \
    vendor.vibrator.thud_frequency_hz=100

# USB configfs
PRODUCT_PROPERTY_OVERRIDES += \
	ro.vendor.usb.pid.adb=7104 \
	ro.vendor.usb.pid.accessory=EE0A \
	ro.vendor.usb.pid.accessory.adb=7105 \
	ro.vendor.usb.pid.accessory.audio_source=EE0C \
	ro.vendor.usb.pid.accessory.audio_source.adb=EE0D \
	ro.vendor.usb.pid.audio_source=EE0B \
	ro.vendor.usb.pid.audio_source.adb=7106 \
	ro.vendor.usb.pid.ncm=7107 \
	ro.vendor.usb.pid.ncm.adb=7108 \
	ro.vendor.usb.pid.midi=7109 \
	ro.vendor.usb.pid.midi.adb=710A \
	ro.vendor.usb.pid.uvc=710B \
	ro.vendor.usb.pid.uvc.adb=710C \
	ro.vendor.usb.vid=057E \
	ro.vendor.usb.pid.mtp=2000 \
	ro.vendor.usb.pid.mtp.adb=2000 \
	ro.vendor.usb.pid.ptp=2000 \
	ro.vendor.usb.pid.ptp.adb=2000 \
	ro.vendor.usb.pid.rndis=2000 \
	ro.vendor.usb.pid.rndis.adb=2000 \
	ro.vendor.usb.vid=057E \
	ro.recovery.usb.vid=057E \
	ro.recovery.usb.adb.pid=2000 \
	ro.recovery.usb.fastboot.pid=2000
