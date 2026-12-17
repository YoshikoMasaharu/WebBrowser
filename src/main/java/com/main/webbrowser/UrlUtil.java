package com.main.webbrowser;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

// URLを管理するクラス
public final class UrlUtil {
	public static final String GOOGLE_URL = "https://www.google.com/";
	private static final String SEARCH_URL = "https://www.google.com/search?q=";
	
	private UrlUtil () {}
	
	// URLを適切な形に変換
	// でたらめなワードをアドレスバーに入力するとGoogle検索される
	public static String toURL(String url) {
		String str = url.trim();
		String adjust;
		
		if(str.isEmpty()) {
			return null;
		}else if(str.contains(" ")) {
			adjust = SEARCH_URL + urlEncoder(str);
		}else if(str.startsWith("https://") || str.startsWith("http://")) {
			adjust = str;
		}else if(str.contains(".") || str.startsWith("localhost")) {
			if(str.startsWith("localhost")) {
				adjust = "http://" + str;
			}else {
				adjust = "https://" + str;
			}
		}else {
			adjust = SEARCH_URL + urlEncoder(str);
		}
		
		return adjust;
	}
	
	// URLをUTF8にエンコード
	private static String urlEncoder(String url) {
		String encodeURL = URLEncoder.encode(url, StandardCharsets.UTF_8);
		
		return encodeURL;
	}
}
