package com.example.awsfinalspringboot;

public class ItemWithVotes {
    private Long id;
    private String title;
    private String content;
    private String imageUrl;
    private long votes;
    private boolean hasVoted;

    public ItemWithVotes(Board board, long votes, boolean hasVoted) {
        this.id = board.getId();
        this.title = board.getTitle();
        this.content = board.getContent();
        this.imageUrl = board.getImageUrl();
        this.votes = votes;
        this.hasVoted = hasVoted;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public long getVotes() { return votes; }
    public void setVotes(long votes) { this.votes = votes; }

    public boolean isHasVoted() { return hasVoted; }
    public void setHasVoted(boolean hasVoted) { this.hasVoted = hasVoted; }
}