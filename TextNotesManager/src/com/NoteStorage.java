package com;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class NoteStorage {
	private final Path notesDir;
	private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

	public NoteStorage(String directory) throws IOException {
		notesDir = Paths.get(directory);
		if (Files.notExists(notesDir)) {
			Files.createDirectories(notesDir);
		}
	}

	public void save(Note note) throws IOException {
		String safeTitle = sanitizeFilename(note.getTitle());
		String fileName = String.format("%s__%s__%s.text", LocalDateTime.now().format(TS_FMT), safeTitle,
				UUID.randomUUID().toString().substring(0, 8));
		Path file = notesDir.resolve(fileName);
		try(FileWriter fw = new FileWriter(file.toFile(),false)){
			fw.write(note.getTitle() + System.lineSeparator());
			fw.write("__create : " + note.getCreatedAt() + System.lineSeparator());
			fw.write("__modified : " + note.getModifiedAt() + System.lineSeparator());
			fw.write(System.lineSeparator());
			fw.write(note.getContent());
		}

	}
	
	public List<Path> listFiles() throws IOException{
		List<Path> files = new ArrayList<Path>();
		try(DirectoryStream<Path> ds = Files.newDirectoryStream(notesDir,"*.text")){
			for(Path p : ds) files.add(p);
		}
		files.sort(Comparator.reverseOrder());
		return files;
	}
	
	public Note read(Path file) throws IOException{
		try(BufferedReader br = new BufferedReader(new FileReader(file.toFile()))){
			String title = br.readLine();
			String createdLine = br.readLine();
			String modifiedLine = br.readLine();
			
			br.readLine();
			StringBuilder content = new StringBuilder();
			String line ;
			while((line = br.readLine()) != null) {
				content.append(line).append(System.lineSeparator());
			}
			LocalDateTime created = LocalDateTime.now();
			LocalDateTime modified = LocalDateTime.now();
			if(createdLine != null && createdLine.startsWith("__created:")) {
				created = LocalDateTime.parse(createdLine.substring(10));
			}
			if(modifiedLine != null && modifiedLine.startsWith("__modified:")) {
				modified = LocalDateTime.parse(modifiedLine.substring(11));
			}
			return new Note(title,content.toString().trim(),created,modified,file);
		}
	}
	public void update(Note note) throws IOException{
		if(note.getFilePath()==null) throw new IOException("Note file path is missing");
		try(FileWriter fw = new FileWriter(note.getFilePath().toFile(),false)){
			fw.write(note.getTitle() + System.lineSeparator());
			fw.write("__created:"+ note.getCreatedAt() + System.lineSeparator());
			fw.write("__modified:" + LocalDateTime.now() + System.lineSeparator());
			fw.write(System.lineSeparator());
			fw.write(note.getContent());
		}
	}
	public void delete (Path file) throws IOException{
		Files.delete(file);
	}
	private String sanitizeFilename(String s) {
		String safe = s.replaceAll("[^a-zA-Z0-9.-]", "_");
		return safe.isEmpty() ? "note" : safe;
	}
}






















