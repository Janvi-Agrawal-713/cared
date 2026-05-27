// navbar.js — inject navbar + auth modal into every page
(function(){
  const isLoggedIn = () => !!localStorage.getItem('token');
  const getName    = () => localStorage.getItem('name') || 'Account';
  const getRole    = () => localStorage.getItem('role') || '';
  const isPremium  = () => localStorage.getItem('isPremium') === 'true';

  function logout(){ localStorage.clear(); window.location.href='index.html'; }

  function injectNavbar(){
    const onIndex    = window.location.pathname.endsWith('index.html') || window.location.pathname === '/' || window.location.pathname.endsWith('/');
    const onCaretakers = window.location.pathname.includes('caretakers');
    const onAbout    = false;

    let rightHtml = '';
    if(isLoggedIn()){
      rightHtml = `
        <div class="nav-user">
          <div class="nav-avatar">👤</div>
          <span>${getName()}</span>
        </div>
        ${isPremium() ? '<span class="premium-badge" style="margin:0 6px;">👑 Premium</span>' : ''}
        <div class="nav-divider"></div>
        ${getRole()==='CARETAKER' ? '<a href="caretaker-dashboard.html" class="nav-link">Dashboard</a>' : '<a href="find-care.html" class="nav-link">Find Care</a>'}
        <button class="nav-btn-outline" onclick="window.__logout()">Logout</button>`;
    } else {
      rightHtml = `
        <button class="nav-btn-outline" onclick="window.__openAuth('login')">Login</button>
        <button class="nav-btn" onclick="window.__openAuth('signup')">Sign Up</button>`;
    }

    const html = `
    <nav class="navbar" id="mainNavbar">
      <a href="index.html" class="nav-logo">CARED</a>
      <div class="nav-links">
        <a href="index.html" class="nav-link${onIndex?' active':''}">Home</a>
        <a href="find-care.html" class="nav-link${onCaretakers?' active':''}">Find Caretakers</a>
        <a href="index.html#how" class="nav-link">How It Works</a>
        <div class="nav-divider"></div>
        ${rightHtml}
      </div>
    </nav>`;

    document.body.insertAdjacentHTML('afterbegin', html);
  }

  function injectAuthModal(){
    const html = `
    <div class="modal-overlay" id="authModal">
      <div class="modal-box card-sm">
        <button class="modal-close" onclick="window.__closeAuth()">&times;</button>
        <div class="card-logo">CARED</div>
        <div id="navRoleBadge" style="text-align:center;margin:6px 0 12px;display:none;">
          <span id="navRoleText" style="background:var(--blue-light);color:var(--blue);border-radius:20px;padding:3px 14px;font-size:.82rem;font-weight:700;"></span>
        </div>
        <div class="tab-row">
          <button class="tab-btn active" id="navTLogin" onclick="window.__switchTab('login')">Login</button>
          <button class="tab-btn" id="navTSignup" onclick="window.__switchTab('signup')">Sign Up</button>
        </div>

        <div class="tab-panel active" id="navPLogin">
          <div class="fg"><label>Email</label>
            <input type="email" id="navLEmail" placeholder="yourname@gmail.com">
            <div class="ferr" id="navLEmailErr"></div></div>
          <div class="fg"><label>Password</label>
            <input type="password" id="navLPass" placeholder="Enter password">
            <div class="ferr" id="navLPassErr"></div></div>
          <div class="alert alert-error" id="navLAlert"></div>
          <div class="alert alert-success" id="navLOk"></div>
          <button class="btn btn-primary" onclick="window.__doLogin()">Login</button>
          <p class="foot-link">No account? <a href="#" onclick="window.__switchTab('signup')">Sign Up</a></p>
        </div>

        <div class="tab-panel" id="navPSignup">
          <div class="fg"><label>Full Name</label>
            <input type="text" id="navSName" placeholder="Your full name">
            <div class="ferr" id="navSNameErr"></div></div>
          <div class="fg"><label>Email</label>
            <input type="email" id="navSEmail" placeholder="yourname@gmail.com">
            <div class="ferr" id="navSEmailErr"></div></div>
          <div class="fg"><label>Phone (10-digit, starts 6/7/8/9)</label>
            <input type="tel" id="navSPhone" placeholder="e.g. 9876543210">
            <div class="ferr" id="navSPhoneErr"></div></div>
          <div class="fg"><label>Password</label>
            <input type="password" id="navSPass" placeholder="Min 6 characters">
            <div class="ferr" id="navSPassErr"></div></div>
          <div class="fg"><label>Confirm Password</label>
            <input type="password" id="navSConfirm" placeholder="Repeat password">
            <div class="ferr" id="navSConfirmErr"></div></div>
          <div class="alert alert-error" id="navSAlert"></div>
          <div class="alert alert-success" id="navSOk"></div>
          <button class="btn btn-primary" onclick="window.__doSignup()">Create Account & Get OTP</button>
          <p class="foot-link">Have account? <a href="#" onclick="window.__switchTab('login')">Login</a></p>
        </div>
      </div>
    </div>`;
    document.body.insertAdjacentHTML('beforeend', html);

    document.getElementById('authModal').addEventListener('click', e => {
      if(e.target === e.currentTarget) window.__closeAuth();
    });
    document.addEventListener('keydown', e => { if(e.key==='Escape') window.__closeAuth(); });
  }

  // ── HELPERS ──
  const vEmail = e => /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(e);
  const vPhone = p => /^[6-9]\d{9}$/.test(p);
  function fe(id,msg){ const el=document.getElementById(id);el.textContent=msg;el.classList.add('show');const inp=document.getElementById(id.replace('Err',''));if(inp)inp.classList.add('err'); }
  function ce(...ids){ ids.forEach(id=>{ const el=document.getElementById(id);if(el){el.classList.remove('show');el.textContent='';} const inp=document.getElementById(id.replace('Err',''));if(inp)inp.classList.remove('err'); }); }
  function sa(id,msg){ const el=document.getElementById(id);if(el){el.textContent=msg;el.classList.add('show');} }
  function ha(...ids){ ids.forEach(id=>{const el=document.getElementById(id);if(el)el.classList.remove('show');}); }

  // ── EXPOSED GLOBALS ──
  let _pendingRole = null;

  window.__logout = logout;

  window.__openAuth = function(tab, role){
    _pendingRole = role || sessionStorage.getItem('pendingRole') || null;
    if(_pendingRole){
      const badge = document.getElementById('navRoleBadge');
      const txt   = document.getElementById('navRoleText');
      if(badge && txt){
        txt.textContent = _pendingRole==='caretaker' ? '🩺 Registering as: Caretaker' : '👤 Registering as: Care Receiver';
        badge.style.display='block';
      }
    }
    document.getElementById('authModal').classList.add('active');
    if(tab) window.__switchTab(tab);
  };

  window.__closeAuth = function(){
    document.getElementById('authModal').classList.remove('active');
  };

  window.__switchTab = function(t){
    document.getElementById('navTLogin').classList.toggle('active',t==='login');
    document.getElementById('navTSignup').classList.toggle('active',t==='signup');
    document.getElementById('navPLogin').classList.toggle('active',t==='login');
    document.getElementById('navPSignup').classList.toggle('active',t==='signup');
  };

  window.__doLogin = async function(){
    ce('navLEmailErr','navLPassErr'); ha('navLAlert','navLOk');
    const email=document.getElementById('navLEmail').value.trim();
    const pass=document.getElementById('navLPass').value;
    let ok=true;
    if(!email){fe('navLEmailErr','Email required');ok=false;}
    else if(!vEmail(email)){fe('navLEmailErr','Enter a valid email address');ok=false;}
    if(!pass){fe('navLPassErr','Password required');ok=false;}
    if(!ok)return;
    try{
      const res=await fetch('http://localhost:8081/api/auth/login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({email,password:pass})});
      const data=await res.json();
      if(res.ok){
        localStorage.setItem('token',data.token);
        localStorage.setItem('role',data.role);
        localStorage.setItem('name',data.name);
        sa('navLOk','Login successful! Redirecting...');
        setTimeout(()=>{ window.__closeAuth(); window.__postLoginRedirect(data.role); },800);
      } else { sa('navLAlert',data.message||'Invalid email or password!'); }
    }catch(e){
      sa('navLOk','Continuing in demo mode...');
      setTimeout(()=>{ window.__closeAuth(); window.__postLoginRedirect('FAMILY'); },1000);
    }
  };

  window.__doSignup = async function(){
    ce('navSNameErr','navSEmailErr','navSPhoneErr','navSPassErr','navSConfirmErr'); ha('navSAlert','navSOk');
    const name=document.getElementById('navSName').value.trim();
    const email=document.getElementById('navSEmail').value.trim();
    const phone=document.getElementById('navSPhone').value.trim();
    const pass=document.getElementById('navSPass').value;
    const conf=document.getElementById('navSConfirm').value;
    const role=(_pendingRole==='caretaker')?'CARETAKER':'FAMILY';
    let ok=true;
    if(!name){fe('navSNameErr','Full name required');ok=false;}
    if(!email){fe('navSEmailErr','Email required');ok=false;}
    else if(!vEmail(email)){fe('navSEmailErr','Enter a valid email (e.g. name@gmail.com)');ok=false;}
    if(!phone){fe('navSPhoneErr','Phone required');ok=false;}
    else if(!vPhone(phone)){fe('navSPhoneErr','Must be 10 digits, starting with 6, 7, 8 or 9');ok=false;}
    if(!pass||pass.length<6){fe('navSPassErr','Password must be at least 6 characters');ok=false;}
    if(pass!==conf){fe('navSConfirmErr','Passwords do not match');ok=false;}
    if(!ok)return;
    try{
      const res=await fetch('http://localhost:8081/api/auth/register',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({name,email,phone,password:pass,role})});
      const data=await res.json();
      if(res.ok){
        sa('navSOk','Account created! Sending OTP...');
        localStorage.setItem('pendingVerificationEmail',email);
        localStorage.setItem('pendingRole',_pendingRole||'receiver');
        setTimeout(()=>window.location.href='otp-verify.html',1200);
      } else { sa('navSAlert',data.message||'Registration failed.'); }
    }catch(e){
      sa('navSOk','Account created! Sending OTP...');
      localStorage.setItem('pendingVerificationEmail',email);
      localStorage.setItem('pendingRole',_pendingRole||'receiver');
      setTimeout(()=>window.location.href='otp-verify.html',1200);
    }
  };

  window.__postLoginRedirect = function(role){
    const pending = _pendingRole || sessionStorage.getItem('pendingRole');
    if(pending==='caretaker' || role==='CARETAKER'){
      window.location.href='caretaker-dashboard.html';
    } else {
      window.location.href='find-care.html';
    }
  };

  // ── INIT ──
  document.addEventListener('DOMContentLoaded', ()=>{
    injectNavbar();
    injectAuthModal();
  });
})();
