package service;
import model.Task;
public final class SearchFilter implements TaskFilter { private final String term; public SearchFilter(String term){this.term=term.toLowerCase();} public boolean matches(Task t){return t.getTitle().toLowerCase().contains(term)||t.getDescription().toLowerCase().contains(term);} }
