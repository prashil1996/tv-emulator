package com.prashil.tvstreamer.data.local.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object Keys {
    val HOME_URL = stringPreferencesKey("home_url")
    val SEARCH_URL = stringPreferencesKey("search_url")
    val MOVIES_URL = stringPreferencesKey("movies_url")
    val TV_SHOWS_URL = stringPreferencesKey("tv_shows_url")
    val ALLOWED_DOMAIN = stringPreferencesKey("allowed_domain")
    val ADBLOCK_ENABLED = booleanPreferencesKey("adblock_enabled")
    val WHITELIST_DOMAINS = stringPreferencesKey("whitelist_domains")
    val CUSTOM_RULES = stringPreferencesKey("custom_rules")
    val FILTER_LIST_URLS = stringPreferencesKey("filter_list_urls")
    val BLOCKED_REQUEST_COUNT = longPreferencesKey("blocked_request_count")
    val LAST_FILTER_UPDATE = longPreferencesKey("last_filter_update")
    val USER_AGENT = stringPreferencesKey("user_agent")
    val DEBUG_OVERLAY = booleanPreferencesKey("debug_overlay")
}
