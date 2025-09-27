package com;

import java.nio.file.Path;
import java.time.LocalDateTime;

public class Note {
	
	private String title;
	private String content;
	private LocalDateTime createdAt;
	private LocalDateTime modifiedAt;
	private Path filePath;
	public Note(String title, String content) {
		super();
		this.title = title;
		this.content = content;
		this.createdAt = LocalDateTime.now();
		this.modifiedAt = LocalDateTime.now();
	}
	public Note(String title, String content, LocalDateTime createdAt, LocalDateTime modifiedAt, Path filePath) {
		super();
		this.title = title;
		this.content = content;
		this.createdAt = createdAt;
		this.modifiedAt = modifiedAt;
		this.filePath = filePath;
	}
	public String getTitle() {
		return title;
	}
	public String getContent() {
		return content;
	}
	
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
	
	public LocalDateTime getModifiedAt() {
		return modifiedAt;
	}
	public Path getFilePath() {
		return filePath;
	}
	
	public void setTitle(String title) {
		this.title = title;
		this.modifiedAt = LocalDateTime.now();
	}
	
	public void setContent(String content) {
		this.content = content;
		this.modifiedAt = LocalDateTime.now();
	}
		
}
