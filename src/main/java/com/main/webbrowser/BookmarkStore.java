package com.main.webbrowser;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;

// ブックマークに関するクラス
public class BookmarkStore {
	private final Map<String, Bookmark> bookmarks = new LinkedHashMap<>();
	private final Path homepath = Path.of(System.getProperty("user.home"), Constants.BOOKMARK_SAVE_DIRECTORY);
	private final Path bookmarkKeepFile = homepath.resolve(Constants.BOOKMARK_SAVE_FILE);
	
	public BookmarkStore() {
		try {
			load();
		}catch(IOException e) {
			e.printStackTrace();
		}
	}
	
	public boolean addBookmark(String title, String url) {
		Bookmark bookmark = new Bookmark(title, url);
		boolean isPut = false;
		
		if(bookmarks.putIfAbsent(url, bookmark) == null) isPut = true;
		
		if(isPut) {
			try {
				save();
			}catch(IOException e) {
				e.printStackTrace();
			}
		}
		
		return isPut;
	}
	
	public List<Bookmark> getAll() {
		return List.copyOf(bookmarks.values());
	}
	
	public void save() throws IOException {
		Files.createDirectories(homepath);
		List<String> list = new ArrayList<>();
		
		for(Map.Entry<String, Bookmark> entry : bookmarks.entrySet()) {
			Bookmark b = entry.getValue();
			String title = (b.title() == null) ? "" : b.title().replaceAll("[\\t\\r\\n]", " ");
			list.add(title + "\t" + b.url());
		}
		Files.write(bookmarkKeepFile, list);
	}
	
	public void load() throws IOException {
		List<String> list;
		
		if(Files.exists(bookmarkKeepFile)) {
			list = Files.readAllLines(bookmarkKeepFile);
		}else {
			return;
		}
		
		for(String l : list) {
			String[] parts = l.split("\t", 2);
			if(parts.length < 2) continue;
			
			String title = parts[0];
			String url = parts[1];
			bookmarks.put(url, new Bookmark(title, url));
		}
	}
	
	public boolean removeBookmark(String url) {
		boolean isRemove = false;
		try {
			if(bookmarks.remove(url) != null) {
				isRemove = true;
				save();
			}
		}catch(IOException e) {
			e.printStackTrace();
		}
		
		return isRemove;
	}
	
	public boolean isBookmarked(String url) {
		return bookmarks.containsKey(url);
	}
}
