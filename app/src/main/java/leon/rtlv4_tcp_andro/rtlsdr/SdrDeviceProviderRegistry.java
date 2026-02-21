package leon.rtlv4_tcp_andro.rtlsdr;

import leon.rtlv4_tcp_andro.core.devices.SdrDeviceProvider;
import leon.rtlv4_tcp_andro.rtlsdr.driver.RtlSdrDeviceProvider;

public class SdrDeviceProviderRegistry {
    final static SdrDeviceProvider[] SDR_DEVICE_PROVIDERS = new SdrDeviceProvider[] {
            new RtlSdrDeviceProvider(),
    };
}
