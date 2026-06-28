package com.web.api;

import com.web.entity.Comment;
import com.web.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comment")
@CrossOrigin
public class CommentApi {

    @Autowired
    private CommentService commentService;

    @GetMapping("/public/location/{locationId}")
    public ResponseEntity<Page<Comment>> findByLocation(@PathVariable Long locationId, Pageable pageable) {
        return ResponseEntity.ok(commentService.findByLocation(locationId, pageable));
    }

    // route theo pattern "/user/**" giống ContactApi -> không cần ROLE cụ thể,
    // nhưng service sẽ tự kiểm tra người dùng đã đăng nhập (SecurityUtils)
    @PostMapping("/user/save")
    public ResponseEntity<Comment> save(@RequestBody Comment comment) {
        return new ResponseEntity<>(commentService.save(comment), HttpStatus.CREATED);
    }

    @DeleteMapping("/user/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        commentService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
