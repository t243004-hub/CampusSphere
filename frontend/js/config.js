/*
 * Public browser configuration.
 * Supabase URL and publishable/anon key are intended for browser use.
 * NEVER put service_role keys, database passwords, Google client secrets or Telegram bot tokens here.
 */
window.CAMPUSSPHERE_CONFIG = {
  supabaseUrl: "https://fpglwdmceeipweehlkmy.supabase.co",
  supabaseAnonKey: "sb_publishable_kbX9UCy90DsEOc3gLD3HYQ_3ZdqUiSD",
  // Email confirmations always return to the deployed app, even when signup starts on localhost.
  authRedirectUrl: "https://t243004-hub.github.io/CampusSphere/",
  // Deployed CampusSphere Spring Boot API (Render).
  apiBaseUrl: "https://campussphere-api-tsbm.onrender.com"
};
