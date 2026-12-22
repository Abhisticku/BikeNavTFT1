#include <WiFi.h>
#include <Adafruit_ILI9341.h>
#include <TJpg_Decoder.h>
const char* SSID = "YOUR_HOTSPOT_NAME";
const char* PASS = "YOUR_HOTSPOT_PASSWORD";
Adafruit_ILI9341 tft(5, 21, 22);   // CS, DC, RESET
WiFiClient phone;
static uint8_t jpg[40000];

bool out(int16_t x, int16_t y, uint16_t w, uint16_t h, uint16_t* b) {
  tft.drawRGBBitmap(x, y, b, w, h);
  return true;
}
void msg(const char* t) {
  tft.fillScreen(ILI9341_BLACK);
  tft.setCursor(10, 150);
  tft.print(t);
}
void setup() {
  tft.begin();
  tft.setTextSize(2);
  TJpgDec.setCallback(out);
  WiFi.mode(WIFI_STA);
  WiFi.setSleep(false);
  WiFi.begin(SSID, PASS);
  msg("Joining hotspot");
}
void loop() {
  if (WiFi.status() != WL_CONNECTED) { delay(500); return; }
  if (!phone.connected()) {
    phone.stop();
    // the phone is the hotspot, so it is the gateway
    if (!phone.connect(WiFi.gatewayIP(), 5000)) { msg("Press START in app"); delay(2000); return; }
    msg("Connected");
  }
  if (phone.available() < 4) { delay(5); return; }
  uint8_t h[4];
  phone.readBytes(h, 4);
  uint32_t n = ((uint32_t)h[0] << 24) | ((uint32_t)h[1] << 16) | (h[2] << 8) | h[3];
  if (n == 0 || n > sizeof(jpg) || phone.readBytes(jpg, n) != n) { phone.stop(); return; }
  TJpgDec.drawJpg(0, 0, jpg, n);
}
