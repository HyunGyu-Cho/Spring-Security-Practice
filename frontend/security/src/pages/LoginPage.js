import {useState} from "react"

const LoginPage = () => {
    const [email, setEmail] = useState("")
    const [password, setPassword] = useState("")

    const handleSubmit = () => {
        
    }
    return (
        <div id="container">
            <div id="inputBox">

                <div id="IDFORM">이메일:
                    <input type="email"
                    value={email}
                    onChange={(e)=>setEmail(e.target.value)}></input>
                </div>

                <div id="PWFROM">비밀번호: 
                    <input type="password"
                    value={password}
                    onChange={(e)=>setPassword(e.target.value)}></input>
                </div>

                <button onClick={handleSubmit}>로그인</button>
            </div>
        </div>
    )
}

export default LoginPage;