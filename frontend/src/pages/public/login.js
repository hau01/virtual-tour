import {toast } from 'react-toastify';
import { useState, useEffect } from 'react'
import 'react-toastify/dist/ReactToastify.css';
import logologin from '../../assest/images/logologin.jpg'
import {postMethodPayload} from '../../services/request'
import Swal from 'sweetalert2'
import { GoogleOAuthProvider } from '@react-oauth/google';
import { GoogleLogin } from '@react-oauth/google';

async function handleLogin(event) {
    event.preventDefault();
    const payload = {
        email: event.target.elements.username.value,
        password: event.target.elements.password.value
    };
    const res = await postMethodPayload('/api/user/login/email', payload);
    
    var result = await res.json()
    console.log(result);
    if (res.status == 417) {
        toast.warning(result.defaultMessage);
    }
    if(res.status < 300){
        toast.success('Đăng nhập thành công!');
        await new Promise(resolve => setTimeout(resolve, 1000));
        localStorage.setItem("token", result.token);
        localStorage.setItem("user", JSON.stringify(result.user));
        if (result.user.authorities.name === "ROLE_ADMIN") {
            window.location.href = 'admin/account';
        }
        if (result.user.authorities.name === "ROLE_EMPLOYEE") {
            window.location.href = '/employee/home';
        }
    }
};

function PublicLogin(){
    const [errorMessage, setErrorMessage] = useState('');
    const [showError, setShowError] = useState(false);


    return (
        <div className="login-section">
            <div className="block-img-login">
                <img src="image/logo.jpg" alt="Logo" className="img-logo-login" />
            </div>
            
            <div className="content-modal-login">
                <form onSubmit={handleLogin} method="post">
                    
                    {/* Hiển thị thông báo lỗi bằng điều kiện của React */}
                    {showError && (
                        <div className="alert alert-danger alert-dismissible fade show mt-3" role="alert">
                            <span id="errorLogin">{errorMessage || "Lỗi xảy ra"}</span>
                            <button 
                                type="button" 
                                className="btn-close" 
                                data-bs-dismiss="alert" 
                                aria-label="Close"
                                onClick={() => setShowError(false)}
                            ></button>
                        </div>
                    )}

                    <input 
                        type="text" 
                        name="username" 
                        id="username" 
                        className="form-control input-login" 
                        placeholder="Nhập email của bạn" 
                    />
                    <input 
                        type="password" 
                        id="password" 
                        required 
                        name="password" 
                        className="form-control input-login" 
                        placeholder="Mật khẩu" 
                    />
                    
                    <br /> {/* Thẻ <br> phải có dấu gạch chéo đóng */}
                    
                    <input 
                        type="checkbox" 
                        name="remember-me" 
                        defaultChecked={true} // Trong React nên dùng defaultChecked thay vì checked nếu không dùng state quản lý
                        id="remember-me" 
                    /> 
                    <label htmlFor="remember-me">Ghi nhớ đăng nhập</label> {/* Đổi for thành htmlFor */}
                    
                    <button type="submit" className="w-100 btn btn-primary btn-login-main form-control">
                        Đăng Nhập
                    </button>
                </form>

                <div className="auth-links">
                    <a href="/forgot" className="forgot-link">Quên mật khẩu?</a>
                </div>
            </div>
        </div>
    );
}
export default PublicLogin;