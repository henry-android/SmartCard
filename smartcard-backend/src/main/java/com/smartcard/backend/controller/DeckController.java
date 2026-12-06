package com.smartcard.backend.controller;

import com.smartcard.backend.entity.Deck;
import com.smartcard.backend.entity.User;
import com.smartcard.backend.service.DeckService;
import com.smartcard.backend.dto.ApiDtos.DeckRequest;
import com.smartcard.backend.dto.ApiDtos.DeckResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/decks")
public class DeckController {
    @Autowired
    private DeckService deckService;

    @GetMapping
    public List<DeckResponse> getAllDecks(HttpSession session) {
        Object value = session.getAttribute("loggedInUser");
        User user = value instanceof User loggedInUser ? loggedInUser : null;
        return deckService.getVisibleDecks(user).stream().map(DeckResponse::from).toList();
    }

    @GetMapping("/{id}")
    public Optional<DeckResponse> getDeckById(@PathVariable Integer id) {
        return deckService.getDeckById(id).map(DeckResponse::from);
    }

    @PostMapping
    public ResponseEntity<?> createDeck(@Valid @RequestBody DeckRequest request, HttpSession session) {
        Object value = session.getAttribute("loggedInUser");
        if (!(value instanceof User user)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Sign in to create a deck."));
        }
        Deck deck = toDeck(request);
        deck.setUser(user);
        return ResponseEntity.ok(DeckResponse.from(deckService.saveDeck(deck)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDeck(
            @PathVariable Integer id,
            @Valid @RequestBody DeckRequest request,
            HttpSession session) {
        Object value = session.getAttribute("loggedInUser");
        if (!(value instanceof User user)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Sign in to update a deck."));
        }

        Optional<Deck> existing = deckService.getDeckById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if (existing.get().getUser() == null || !user.getId().equals(existing.get().getUser().getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Only the deck owner can update this deck."));
        }

        Deck deck = toDeck(request);
        deck.setId(id);
        deck.setUser(user);
        return ResponseEntity.ok(DeckResponse.from(deckService.saveDeck(deck)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDeck(@PathVariable Integer id, HttpSession session) {
        Object value = session.getAttribute("loggedInUser");
        if (!(value instanceof User user)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Sign in to delete a deck."));
        }

        Optional<Deck> deck = deckService.getDeckById(id);
        if (deck.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if (deck.get().getUser() == null || !user.getId().equals(deck.get().getUser().getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Only the deck owner can delete this deck."));
        }

        deckService.deleteDeck(id);
        return ResponseEntity.noContent().build();
    }

    private Deck toDeck(DeckRequest request) {
        Deck deck = new Deck();
        deck.setTitle(request.title().trim());
        deck.setDescription(request.description());
        deck.setSubject(request.subject());
        if (request.isPublic() != null) {
            deck.setIsPublic(request.isPublic());
        }
        return deck;
    }
}
