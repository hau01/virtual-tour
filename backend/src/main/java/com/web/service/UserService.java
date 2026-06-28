package com.web.service;

import com.web.dto.response.CustomUserDetails;
import com.web.dto.request.TokenDto;
import com.web.entity.Authority;
import com.web.entity.User;
import com.web.exception.MessageException;
import com.web.jwt.JwtTokenProvider;
import com.web.mapper.UserMapper;
import com.web.repository.AuthorityRepository;
import com.web.repository.UserRepository;
import com.web.utils.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.criteria.Predicate;
import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.*;

@Component
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthorityRepository authorityRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private MailService mailService;

    @Autowired
    private UserUtils userUtils;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;


    @Value("${url.frontend}")
    private String feUrl;


    @Transactional
    public TokenDto login(String email, String password, String tokenFcm) throws Exception {
        Optional<User> users = userRepository.findByEmail(email);
        // check infor user
        checkUser(users);
        if(passwordEncoder.matches(password, users.get().getPassword())){
            CustomUserDetails customUserDetails = new CustomUserDetails(users.get());
            String token = jwtTokenProvider.generateToken(customUserDetails);
            TokenDto tokenDto = new TokenDto();
            tokenDto.setToken(token);
            tokenDto.setUser(userMapper.userToUserDto(users.get()));
            if(tokenFcm != null){
                if (!tokenFcm.equals("")){
                    users.get().setTokenFcm(tokenFcm);
                    userRepository.save(users.get());
                }
            }
            return tokenDto;
        }
        else{
            throw new MessageException("Mật khẩu không chính xác", 400);
        }
    }



    public User addAccount(User user) {
        userRepository.findByEmail(user.getEmail())
                .ifPresent(exist->{
                    if(exist.getActivation_key() != null){
                        throw new MessageException("Tài khoản chưa được kích hoạt", 330);
                    }
                    throw new MessageException("Ẻmail đã được sử dụng", 400);
                });
        user.setCreatedDate(new Date(System.currentTimeMillis()));
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setActived(true);
        User result = userRepository.save(user);
        return result;
    }

    // kich hoat tai khoan
    public void activeAccount(String activationKey, String email) {
        Optional<User> user = userRepository.getUserByActivationKeyAndEmail(activationKey, email);
        user.ifPresent(exist->{
            exist.setActivation_key(null);
            exist.setActived(true);
            userRepository.save(exist);
            return;
        });
        if(user.isEmpty()){
            throw new MessageException("email hoặc mã xác nhận không chính xác", 404);
        }
    }

    public Boolean checkUser(Optional<User> users){
        if(users.isPresent() == false){
            throw new MessageException("Không tìm thấy tài khoản", 404);
        }
        else if(users.get().getActivation_key() != null && users.get().getActived() == false){
            throw new MessageException("Tài khoản chưa được kích hoạt", 300);
        }
        else if(users.get().getActived() == false && users.get().getActivation_key() == null){
            throw new MessageException("Tài khoản đã bị khóa", 500);
        }
        return true;
    }

    public Page<User> getUserByRole(String search,String role, Pageable pageable) {
        Page<User> page = null;
        if(role != null){
            page = userRepository.getUserByRole(search,role, pageable);
        }
        else{
            page = userRepository.findAll(search,pageable);
        }
        return page;
    }

    public void changePass(String oldPass, String newPass) {
        User user = userUtils.getUserWithAuthority();
//        if (user.getUserType().equals(UserType.GOOGLE)) {
//            throw new MessageException("Xin lỗi, chức năng này không hỗ trợ đăng nhập bằng google");
//        }
//        if(isValidPassword(newPass) == false){
//            throw new MessageException("Mật khẩu phải có ít nhất 1 chữ hoa, ký tự đặc biệt và chữ viết thường");
//        }
        if(passwordEncoder.matches(oldPass, user.getPassword())){
            if(passwordEncoder.matches(newPass, user.getPassword())){
                throw new MessageException("Mật khẩu mới không được trùng với mật khảu cũ");
            }
            user.setPassword(passwordEncoder.encode(newPass));
            userRepository.save(user);
        }
        else{
            throw new MessageException("Mật khẩu không chính xác", 500);
        }
    }

    public boolean isValidPassword(String password) {
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*(),.?\":{}|<>])\\S{8,}$";
        return password.matches(regex);
    }

    public void forgotPassword(String email) {
        Optional<User> users = userRepository.findByEmail(email);
        // check infor user
        checkUser(users);
        String randomPass = userUtils.randomPass();
        users.get().setPassword(passwordEncoder.encode(randomPass));
        userRepository.save(users.get());
        mailService.sendEmail(email, "Quên mật khẩu","Cảm ơn bạn đã tin tưởng và xử dụng dịch vụ của chúng tôi:<br>" +
                "Chúng tôi đã tạo một mật khẩu mới từ yêu cầu của bạn<br>" +
                "Tuyệt đối không được chia sẻ mật khẩu này với bất kỳ ai. Bạn hãy thay đổi mật khẩu ngay sau khi đăng nhập<br><br>" +
                "<a style=\"background-color: #2f5fad; padding: 10px; color: #fff; font-size: 18px; font-weight: bold;\">"+randomPass+"</a>",false, true);

    }

    public void guiYeuCauQuenMatKhau(String email) {
        Optional<User> user = userRepository.findByEmail(email);
        checkUser(user);
        String random = userUtils.randomKey();
        user.get().setRememberKey(random);
        userRepository.save(user.get());

        mailService.sendEmail(email, "Đặt lại mật khẩu","Cảm ơn bạn đã tin tưởng và xử dụng dịch vụ của chúng tôi:<br>" +
                "Chúng tôi đã tạo một mật khẩu mới từ yêu cầu của bạn<br>" +
                "Hãy lick vào bên dưới để đặt lại mật khẩu mới của bạn<br><br>" +
                "<a href='"+feUrl+"/reset-password?email="+email+"&key="+random+"' style=\"background-color: #2f5fad; padding: 10px; color: #fff; font-size: 18px; font-weight: bold;\">Đặt lại mật khẩu</a>",false, true);

    }

    public void xacNhanDatLaiMatKhau(String email, String password, String key) {
        Optional<User> user = userRepository.findByEmail(email);
        checkUser(user);
        if(user.get().getRememberKey().equals(key)){
            user.get().setPassword(passwordEncoder.encode(password));
            userRepository.save(user.get());
        }
        else{
            throw new MessageException("Mã xác thực không chính xác");
        }
    }


    public User changeRole(Long id, String role) {
        User user = userRepository.findById(id).get();
        user.setAuthorities(authorityRepository.findByName(role));
        userRepository.save(user);
        return user;
    }



    private String getCellValue(Cell cell){

        if(cell == null){
            return null;
        }

        switch (cell.getCellType()) {

            case STRING:
                return cell.getStringCellValue();

            case NUMERIC:
                return String.valueOf((long)cell.getNumericCellValue());

            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());

            default:
                return null;
        }
    }

    public Page<User> searchUsers(String keyword, String authority, Boolean actived, Long departmentId, Pageable pageable) {
        return userRepository.findAll((root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // tránh duplicate do join many
            query.distinct(true);

        /*
         keyword search
         */
            if (keyword != null && !keyword.trim().isEmpty()) {

                String pattern = "%" + keyword.toLowerCase().trim() + "%";

                predicates.add(cb.or(

                        cb.like(cb.lower(root.get("email")), pattern),

                        cb.like(cb.lower(root.get("fullname")), pattern),

                        cb.like(cb.lower(root.get("phone")), pattern)

                ));
            }


            if (actived != null) {

                predicates.add(cb.equal(root.get("actived"), actived));

            }

            if (authority != null) {
                predicates.add(cb.equal(root.get("authorities").get("name"), authority));
            }

            if (departmentId != null) {
                predicates.add(cb.equal(root.get("department").get("id"), departmentId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));

        }, pageable);
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new MessageException("Không tìm thấy user"));
    }

    public User createOrUpdate(User user) {
        if(user.getId() != null){
            if(userRepository.findByEmailAndId(user.getEmail(), user.getId()) != null){
                throw new MessageException("Email đã được sử dụng cho tài khoản khác");
            }
            User ex = userRepository.findById(user.getId()).get();
            user.setCreatedDate(ex.getCreatedDate());
            if(user.getPassword() == null || user.getPassword().equals("")){
                user.setPassword(ex.getPassword());
            }
            else{
                user.setPassword(passwordEncoder.encode(user.getPassword()));
            }
        }
        else{
            if(userRepository.findByEmail(user.getEmail()).isPresent()){
                throw new MessageException("Email đã được sử dụng cho tài khoản khác");
            }
            if(user.getPassword() == null || user.getPassword().trim().equals("")){
                throw new MessageException("Mật khẩu không được để trống");
            }
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            user.setCreatedDate(new Date(System.currentTimeMillis()));
        }
        userRepository.save(user);
        return user;
    }

    @Transactional
    public void delete(Long id) {
        try {
            userRepository.deleteById(id);
        }catch (Exception e){
            throw new MessageException("User này không thể xóa do có nhiều liên kết");
        }
    }

    public List<User> allTeacher() {
        return userRepository.getUserByRole(Contains.ROLE_EMPLOYEE);
    }



    public Map<String, Object> importFromExcel(MultipartFile file) {
        Map<String, Object> result = new HashMap<>();

        int success = 0;
        int fail = 0;
        Authority authority = authorityRepository.findByName(Contains.ROLE_EMPLOYEE);
        try {

            Workbook workbook = new XSSFWorkbook(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);

            // Bỏ dòng header
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                try {
                    Row row = sheet.getRow(i);
                    if (row == null) continue;

                    User user = new User();

                    user.setEmail(getString(row.getCell(2)));
                    user.setPassword(passwordEncoder.encode(getString(row.getCell(3))));
                    user.setFullname(getString(row.getCell(4)));
                    user.setPhone(getString(row.getCell(5)));
                    user.setActived(Boolean.parseBoolean(getString(row.getCell(6))));


                    user.setActived(true);
                    user.setCreatedDate(new Date(System.currentTimeMillis()));

                    // set department từ param
                    user.setAuthorities(authority);

                    if(userRepository.findByEmail(user.getEmail()).isPresent()){
                        continue;
                    }

                    userRepository.save(user);
                    success++;

                } catch (Exception e) {
                    e.printStackTrace();
                    fail++;
                }
            }

            workbook.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        result.put("success", success);
        result.put("fail", fail);

        return result;
    }

    // ================= helper =================

    private String getString(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                // Giữ nguyên dạng số, tránh scientific notation
                return BigDecimal.valueOf(cell.getNumericCellValue()).toPlainString();
            default:
                return "";
        }
    }

    private Double getDouble(Cell cell) {
        if (cell == null) return null;
        return cell.getNumericCellValue();
    }

    private Date getDate(Cell cell) {
        if (cell == null) return null;
        java.util.Date utilDate = cell.getDateCellValue();
        return new Date(utilDate.getTime());
    }
}
