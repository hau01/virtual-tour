package com.web.service;

import com.web.config.SecurityUtils;
import com.web.entity.Comment;
import com.web.entity.User;
import com.web.exception.MessageException;
import com.web.repository.CommentRepository;
import com.web.repository.UserRepository;
import com.web.utils.Contains;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LocationService locationService;

    public Page<Comment> findByLocation(Long locationId, Pageable pageable) {
        locationService.findById(locationId); // throw 404 nếu địa điểm không tồn tại
        return commentRepository.findByLocationId(locationId, pageable);
    }

    public Comment findById(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new MessageException("Không tìm thấy bình luận với id: " + id, 404));
    }

    @Transactional
    public Comment save(Comment comment) {
        User currentUser = getCurrentUserOrThrow();

        if (comment.getLocationId() == null) {
            throw new MessageException("Bình luận phải gắn với một địa điểm", 400);
        }
        // throw 404 nếu địa điểm không tồn tại
        locationService.findById(comment.getLocationId());

        if (!StringUtils.hasText(comment.getContent())) {
            throw new MessageException("Nội dung bình luận không được để trống", 400);
        }

        if (comment.getRating() == null) {
            comment.setRating(5f);
        } else if (comment.getRating() < 1f || comment.getRating() > 5f) {
            throw new MessageException("Đánh giá (rating) phải nằm trong khoảng 1 đến 5", 400);
        }

        comment.setId(null); // không cho phép update bằng API save, chỉ cho tạo mới
        comment.setUser(currentUser);
        comment.setCreatedDate(LocalDateTime.now());

        Comment saved = commentRepository.save(comment);
        locationService.recalcRating(saved.getLocationId());
        return saved;
    }

    @Transactional
    public void deleteById(Long id) {
        Comment comment = findById(id);
        User currentUser = getCurrentUserOrThrow();

        boolean isOwner = comment.getUser() != null && comment.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getAuthorities() != null
                && Contains.ROLE_ADMIN.equals(currentUser.getAuthorities().getName());

        if (!isOwner && !isAdmin) {
            throw new MessageException("Bạn không có quyền xóa bình luận này", 403);
        }

        Long locationId = comment.getLocationId();
        commentRepository.delete(comment);
        locationService.recalcRating(locationId);
    }

    private User getCurrentUserOrThrow() {
        String email = SecurityUtils.getCurrentUserLogin()
                .orElseThrow(() -> new MessageException("Bạn cần đăng nhập để thực hiện chức năng này", 401));

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new MessageException("Không tìm thấy tài khoản người dùng", 404));
    }
}
