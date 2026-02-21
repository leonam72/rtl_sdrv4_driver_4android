#ifndef __I2C_H
#define __I2C_H
#include <stdint.h>
#include "rtl-sdr.h"

int rtlsdr_check_dongle_model(rtlsdr_dev_t *dev, char *manufact_check, char *product_check);
int rtlsdr_set_bias_tee_gpio(rtlsdr_dev_t *dev, int gpio, int on);
uint32_t rtlsdr_get_tuner_clock(rtlsdr_dev_t *dev);
int rtlsdr_i2c_write_fn(rtlsdr_dev_t *dev, uint8_t addr, uint8_t *buf, int len);
int rtlsdr_i2c_read_fn(rtlsdr_dev_t *dev, uint8_t addr, uint8_t *buf, int len);

#endif
