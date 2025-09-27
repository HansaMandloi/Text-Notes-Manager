package com;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public class NotesManagerApp {
	private static final Scanner SC = new Scanner(System.in);
	private static NoteStorage storage;
	
	public static void main(String[] args) {
		try {
			storage = new NoteStorage(System.getProperty("user.dir") + "/notes");
			new NotesManagerApp().run();
		} catch (IOException e) {
			System.out.println("Failed to initialize: "+e.getMessage());
		}
	}

	private void run() {
		while(true) {
			printMenu();
			String choice = SC.nextLine().trim();
			switch(choice) {
			case "1" -> createNotes();
			case "2" -> listNotes();
			case "3" -> viewNote();
			case "4" -> editNote();
			case "5" -> deleteNote();
			case "0" -> {
				System.out.println("Goodbye!");
				return;
			}
			default -> System.err.println("Unknown option");
			
			}
		}
		
	}
	private void printMenu() {
		System.out.println("\n Text Notes Manager (FileReader/Write)");
		System.out.println("1. Create Note ");
		System.out.println("2. List Notes");
		System.out.println("3. View Note");
		System.out.println("4. Edit Note");
		System.out.println("5. Delete Note ");
		System.out.println("0. Exit");
		System.out.println("Choose : ");
	}
	
	private void createNotes() {
		System.out.println("Title: ");
		String title = SC.nextLine().trim();
		if(title.isEmpty()) title = "Untitle";
		System.out.println("Enter content (end with .end)");
		StringBuilder content = new StringBuilder();
		while(true) {
			String line = SC.nextLine();
			if(".end".equals(line)) break;
			content.append(line).append(System.lineSeparator());
		}
		Note note = new Note(title, content.toString());
		try {
			storage.save(note);
			System.out.println("Note saved");
		} catch (IOException e) {
			System.out.println("Error saving: "+e.getMessage());
		}
		
	}
	
	private void listNotes() {
		try {
			List<Path> files = storage.listFiles();
			if(files.isEmpty()) {
				System.out.println("No notes found.");
				return;
			}
			int i = 1;
			for(Path p : files) {
				Note n = storage.read(p);
				System.out.printf("%d. %s [%s]%n",i++, n.getTitle(),p.getFileName());
			}
		} catch (IOException e) {
			System.out.println("Error listing: "+ e.getMessage());
		}
	}
	
	private Path chooseFile(String action) throws IOException{
		List<Path> files = storage.listFiles();
		if(files.isEmpty()) {
			System.out.println("No notes to " + action + ".");
			return null;
		}
		for(int i = 0;i<files.size();i++) {
			System.out.printf("%d) %s%n",i + 1,files.get(i).getFileName());
		}
		System.out.println("Choose number (0 cancel):");
		int sel = Integer.parseInt(SC.nextLine());
		if(sel <= 0 || sel > files.size()) return null;
		return files.get(sel-1);
	}
	
	private void viewNote() {
		try {
			Path file = chooseFile("view");
			if(file == null) return;
			Note n = storage.read(file);
			System.out.println("\n---"+n.getTitle() + "---\n"+n.getContent());
			
		} catch (IOException e) {
			System.out.println("Error viewing:" +e.getMessage());
		}
	}
	
	private void editNote() {
		try {
			Path file = chooseFile("edit");
			if(file == null) return;
			Note n = storage.read(file);
			System.out.println("New title (enter to keep): ");
			String newTitle = SC.nextLine().trim();
			if(!newTitle.isEmpty()) n.setTitle(newTitle);
			System.out.println("Enter new content (.end to finish):");
			StringBuilder content = new StringBuilder();
			while(true) {
				String line = SC.nextLine();
				if(".end".equals(line)) break;
				content.append(line).append(System.lineSeparator());
			}
			n.setContent(content.toString());
			storage.update(new Note(n.getTitle(),n.getContent(),n.getCreatedAt(),LocalDateTime.now(),file));
			System.out.println("Note update.");
		} catch (IOException e) {
			System.out.println("Error editing:"+e.getMessage());
		}
	}
	private void deleteNote() {
		try {
			Path file = chooseFile("delete");
			if(file == null) return;
			System.out.println("Are you sure (Y/N) ");
			if(SC.nextLine().trim().equalsIgnoreCase("y")) {
				storage.delete(file);
				System.out.println("Deleted");
			}
		} catch (IOException e) {
			System.out.println("Enter deleting:"+e.getMessage());
		}
	}
	

}






















































