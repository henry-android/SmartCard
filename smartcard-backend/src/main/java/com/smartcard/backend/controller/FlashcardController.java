package com.smartcard.backend.controller;

import com.smartcard.backend.entity.Flashcard;
import com.smartcard.backend.service.FlashcardService;
import com.smartcard.backend.service.DeckService;
import com.smartcard.backend.service.SpacedRepetitionService;
import com.smartcard.backend.entity.Deck;
import com.smartcard.backend.entity.User;
import com.smartcard.backend.dto.ApiDtos.FlashcardRequest;
import com.smartcard.backend.dto.ApiDtos.FlashcardResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/flashcards")
public class FlashcardController {
    @Autowired
    private FlashcardService flashcardService;

    @Autowired
    private DeckService deckService;

    @Autowired
    private SpacedRepetitionService spacedRepetitionService;

    public static final int MAX_CARDS_PER_DECK = 50;

    @GetMapping
    public List<FlashcardResponse> getAllFlashcards() {
        return flashcardService.getAllFlashcards().stream().map(FlashcardResponse::from).toList();
    }

    @GetMapping("/{id}")
    public Optional<FlashcardResponse> getFlashcardById(@PathVariable Integer id) {
        return flashcardService.getFlashcardById(id).map(FlashcardResponse::from);
    }

    @GetMapping("/by-deck/{deckId}")
    public List<FlashcardResponse> getFlashcardsByDeck(@PathVariable Integer deckId) {
        return flashcardService.getFlashcardsByDeckId(deckId).stream().map(FlashcardResponse::from).toList();
    }

    @PostMapping
    public ResponseEntity<?> createFlashcard(@Valid @RequestBody FlashcardRequest request,
            @RequestParam(required = false) Integer deckId) {
        Flashcard flashcard = toFlashcard(request);
        if (deckId != null) {
            Deck deck = deckService.getDeckById(deckId).orElse(null);
            if (deck == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Không tìm thấy bộ thẻ."));
            }
            long currentCount = flashcardService.getFlashcardCountByDeckId(deckId);
            if (currentCount >= MAX_CARDS_PER_DECK) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "message", "Bộ thẻ \"" + deck.getTitle() + "\" đã đạt giới hạn tối đa (" + MAX_CARDS_PER_DECK + " thẻ). Không thể thêm thẻ vào bộ này nữa.",
                    "isFull", true,
                    "deckTitle", deck.getTitle(),
                    "currentCount", currentCount
                ));
            }
            flashcard.setDeck(deck);
        }
        Flashcard saved = flashcardService.saveFlashcard(flashcard);
        return ResponseEntity.ok(FlashcardResponse.from(saved));
    }

    public record SaveWrongQuestionRequest(
        @NotBlank @Size(max = 10000) String term,
        @NotBlank @Size(max = 10000) String definition,
        String subject,
        String examTitle
    ) {}

    @PostMapping("/save-wrong-question")
    public ResponseEntity<?> saveWrongQuestion(
            @Valid @RequestBody SaveWrongQuestionRequest req,
            HttpSession session) {
        if (req.term() == null || req.term().isBlank() || req.definition() == null || req.definition().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Nội dung câu hỏi và câu trả lời không được để trống."));
        }

        User user = null;
        Object logged = session.getAttribute("loggedInUser");
        if (logged instanceof User u) {
            user = u;
        }

        String targetSubject = (req.subject() != null && !req.subject().isBlank()) ? req.subject().trim() : "Khác";
        String defaultTitle = "Câu sai - " + targetSubject;

        // Tìm các bộ thẻ của user (hoặc hệ thống) có cùng subject
        List<Deck> candidateDecks;
        if (user != null) {
            final User finalUser = user;
            candidateDecks = deckService.getDecksByUser(user).stream()
                .filter(d -> targetSubject.equalsIgnoreCase(d.getSubject()))
                .filter(d -> d.getTitle() != null && d.getTitle().toLowerCase().contains("câu sai"))
                .toList();
        } else {
            candidateDecks = deckService.getAllDecks().stream()
                .filter(d -> targetSubject.equalsIgnoreCase(d.getSubject()))
                .filter(d -> d.getTitle() != null && d.getTitle().toLowerCase().contains("câu sai"))
                .toList();
        }

        Deck targetDeck = null;
        for (Deck d : candidateDecks) {
            long count = flashcardService.getFlashcardCountByDeckId(d.getId());
            if (count < MAX_CARDS_PER_DECK) {
                targetDeck = d;
                break;
            }
        }

        // Nếu chưa có bộ thẻ nào còn chỗ, tự động tạo mới bộ thẻ cùng chủ đề
        if (targetDeck == null) {
            // Kiểm tra xem đã có bộ nào tên defaultTitle chưa để đánh số suffix nếu cần
            int suffix = candidateDecks.size() + 1;
            String newTitle = suffix == 1 ? defaultTitle : (defaultTitle + " #" + suffix);
            if (newTitle.length() > 30) {
                newTitle = newTitle.substring(0, 30);
            }

            Deck newDeck = new Deck();
            newDeck.setTitle(newTitle);
            newDeck.setSubject(targetSubject);
            newDeck.setDescription("Tập hợp các câu trả lời chưa đúng môn " + targetSubject + " từ bài kiểm tra.");
            newDeck.setUser(user);
            newDeck.setIsPublic(false);
            newDeck.setCreatedAt(new Date());
            targetDeck = deckService.saveDeck(newDeck);
        } else {
            // Đã tìm thấy bộ thẻ, kiểm tra lại xem có bị đầy không
            long currentCount = flashcardService.getFlashcardCountByDeckId(targetDeck.getId());
            if (currentCount >= MAX_CARDS_PER_DECK) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "message", "Bộ thẻ \"" + targetDeck.getTitle() + "\" đã đầy (" + MAX_CARDS_PER_DECK + " thẻ). Vui lòng tạo bộ thẻ mới.",
                    "isFull", true,
                    "deckTitle", targetDeck.getTitle()
                ));
            }
        }

        Flashcard card = new Flashcard();
        card.setTerm(req.term());
        card.setDefinition(req.definition());
        card.setDeck(targetDeck);
        card.setCreatedAt(new Date());
        Flashcard savedCard = flashcardService.saveFlashcard(card);

        long newCount = flashcardService.getFlashcardCountByDeckId(targetDeck.getId());

        return ResponseEntity.ok(Map.of(
            "message", "Đã lưu vào bộ thẻ: " + targetDeck.getTitle(),
            "deckId", targetDeck.getId(),
            "deckTitle", targetDeck.getTitle(),
            "subject", targetDeck.getSubject(),
            "cardCount", newCount,
            "maxCapacity", MAX_CARDS_PER_DECK,
            "card", FlashcardResponse.from(savedCard)
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FlashcardResponse> updateFlashcard(
            @PathVariable Integer id,
            @Valid @RequestBody FlashcardRequest updated) {
        return flashcardService.getFlashcardById(id)
                .map(existing -> {
                    existing.setTerm(updated.term().trim());
                    existing.setDefinition(updated.definition().trim());
                    existing.setImageUrl(updated.imageUrl());
                    return ResponseEntity.ok(FlashcardResponse.from(flashcardService.saveFlashcard(existing)));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public void deleteFlashcard(@PathVariable Integer id) {
        spacedRepetitionService.removeSchedulesForFlashcard(id);
        flashcardService.deleteFlashcard(id);
    }

    private Flashcard toFlashcard(FlashcardRequest request) {
        Flashcard flashcard = new Flashcard();
        flashcard.setTerm(request.term().trim());
        flashcard.setDefinition(request.definition().trim());
        flashcard.setImageUrl(request.imageUrl());
        return flashcard;
    }
}
