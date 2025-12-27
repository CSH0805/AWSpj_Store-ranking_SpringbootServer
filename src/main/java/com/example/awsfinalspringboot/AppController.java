package com.example.awsfinalspringboot;

import io.awspring.cloud.s3.ObjectMetadata;
import io.awspring.cloud.s3.S3Operations;
import io.awspring.cloud.s3.S3Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class AppController {

    private BoardRepository boardRepository;
    private VoteRepository voteRepository;  // 추가!
    private S3Operations s3Operations;

    @Value("${spring.cloud.aws.s3.bucket}")
    private String bucketName;

    public AppController(
            BoardRepository boardRepository,
            VoteRepository voteRepository,  // 추가!
            S3Operations s3Operations
    ) {
        this.boardRepository = boardRepository;
        this.voteRepository = voteRepository;  // 추가!
        this.s3Operations = s3Operations;
    }

    @GetMapping("health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok().body("Success Health Check");
    }

    // 투표수 포함해서 아이템 목록 가져오기
    @GetMapping("items")
    public ResponseEntity<List<ItemWithVotes>> getItems(HttpServletRequest request) {
        String userIp = getClientIp(request);
        List<Board> boards = boardRepository.findAll();

        List<ItemWithVotes> itemsWithVotes = boards.stream()
                .map(board -> {
                    long votes = voteRepository.countByItemId(board.getId());
                    boolean hasVoted = voteRepository.existsByItemIdAndUserIp(board.getId(), userIp);
                    return new ItemWithVotes(board, votes, hasVoted);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok().body(itemsWithVotes);
    }

    // 기존 boards 엔드포인트 (호환성 유지)
    @GetMapping("boards")
    public ResponseEntity<List<Board>> getBoards() {
        List<Board> boards = boardRepository.findAll();
        return ResponseEntity.ok().body(boards);
    }

    // 아이템 추가
    @PostMapping("boards")
    public ResponseEntity<Board> createBoard(
            @RequestPart("image") MultipartFile imageFile,
            @RequestPart("title") String title,
            @RequestPart("content") String content
    ) {
        String originalFilename = imageFile.getOriginalFilename();
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String filename = Instant.now().getEpochSecond() + fileExtension;

        String imageUrl;
        try (InputStream inputStream = imageFile.getInputStream()) {
            S3Resource s3Resource = s3Operations.upload(bucketName, filename, inputStream,
                    ObjectMetadata.builder().contentType(imageFile.getContentType()).build());
            imageUrl = s3Resource.getURL().toString();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Board board = new Board(title, content, imageUrl);
        boardRepository.save(board);
        return ResponseEntity.ok().body(board);
    }

    // 투표하기 API 추가!
    @PostMapping("items/{id}/vote")
    public ResponseEntity<String> vote(@PathVariable Long id, HttpServletRequest request) {
        String userIp = getClientIp(request);

        // 이미 투표했는지 확인
        if (voteRepository.existsByItemIdAndUserIp(id, userIp)) {
            return ResponseEntity.badRequest().body("Already voted");
        }

        // 아이템이 존재하는지 확인
        if (!boardRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        // 투표 저장
        Vote vote = new Vote(id, userIp);
        voteRepository.save(vote);

        return ResponseEntity.ok().body("Vote successful");
    }

    // 클라이언트 IP 가져오기
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}