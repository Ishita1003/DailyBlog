package com.dailytech.lesson;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "lesson")
public class Lesson {
    @Id
    @Column(name = "curriculum_item_id")
    private Long curriculumItemId;

    @Column(nullable = false, length = 500)
    private String introduction;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "key_takeaway", nullable = false, length = 500)
    private String keyTakeaway;

    protected Lesson() { }

    public Long getCurriculumItemId() { return curriculumItemId; }
    public String getIntroduction() { return introduction; }
    public String getContent() { return content; }
    public String getKeyTakeaway() { return keyTakeaway; }
}
