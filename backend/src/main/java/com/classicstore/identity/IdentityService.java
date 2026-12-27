package com.classicstore.identity;
import com.classicstore.common.error.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;
import java.util.UUID;
@Service
public class IdentityService {
 private static final Logger log=LoggerFactory.getLogger(IdentityService.class);
 private final IdentityRepository users;private final PasswordEncoder passwords;private final TokenService tokens;
 private final PasswordResetTokenService resets;private final PasswordResetMailer mailer;private final IdentityProperties props;
 public IdentityService(IdentityRepository u,PasswordEncoder p,TokenService t,PasswordResetTokenService r,PasswordResetMailer m,IdentityProperties props){users=u;passwords=p;tokens=t;resets=r;mailer=m;this.props=props;}
 @Transactional public UserRecord register(IdentityDtos.RegisterRequest r){
  if((r.email()==null||r.email().isBlank())&&(r.phone()==null||r.phone().isBlank()))throw err("EMAIL_OR_PHONE_REQUIRED",400);
  if(r.email()!=null&&users.emailExists(r.email()))throw err("EMAIL_ALREADY_REGISTERED",409);
  if(r.phone()!=null&&users.phoneExists(r.phone()))throw err("PHONE_ALREADY_REGISTERED",409);
  try{return users.create(blank(r.email()),blank(r.phone()),passwords.encode(r.password()),r.firstName(),r.lastName());}
  catch(org.springframework.dao.DuplicateKeyException e){
   String cause=e.getMostSpecificCause().getMessage();
   throw err(cause!=null&&cause.contains("users_email_key")?"EMAIL_ALREADY_REGISTERED":"PHONE_ALREADY_REGISTERED",409);
  }
 }
 public UserRecord login(IdentityDtos.LoginRequest r){
  UserRecord u=users.byIdentifier(r.identifier()).orElseThrow(()->err("INVALID_CREDENTIALS",401));
  if(!u.active()||u.passwordHash()==null||!passwords.matches(r.password(),u.passwordHash()))throw err("INVALID_CREDENTIALS",401);
  return u;
 }
 public IdentityDtos.TokenResponse issue(UserRecord u){return new IdentityDtos.TokenResponse(tokens.issue(u,"access"),tokens.issue(u,"refresh"),"Bearer",props.jwt().accessTtl().toSeconds());}
 public IdentityDtos.TokenResponse refresh(io.jsonwebtoken.Claims claims){
  UserRecord u=users.byId(tokens.subject(claims)).orElseThrow(()->err("INVALID_TOKEN",401));
  if(!u.active())throw err("INVALID_TOKEN",401);
  String tokenRole=claims.get("role",String.class);
  boolean adminToken="ADMIN".equals(tokenRole)||"EDITOR".equals(tokenRole);
  boolean adminAccount="ADMIN".equals(u.role())||"EDITOR".equals(u.role());
  if(adminToken||adminAccount){
   if(!adminToken||!u.role().equals(tokenRole))throw err("FORBIDDEN",403);
   Object version=claims.get("token_version");
   if(!(version instanceof Number number)||number.longValue()!=u.tokenVersion())throw err("INVALID_TOKEN",401);
   if(u.mustChangePassword())throw err("FORBIDDEN",403);
  }
  return issue(u);
 }
 public UserRecord requireUser(UUID id){return users.byId(id).filter(UserRecord::active).orElseThrow(()->err("UNAUTHENTICATED",401));}
 @Transactional public UserRecord updateProfile(UUID id,IdentityDtos.ProfilePatchRequest r){
  requireUser(id);
  try{users.updateProfile(id,r.firstName(),r.lastName(),r.phone());}
  catch(org.springframework.dao.DuplicateKeyException e){throw err("PHONE_ALREADY_REGISTERED",409);}
  return requireUser(id);
 }
 @Transactional public void changePassword(UUID id,IdentityDtos.ChangePasswordRequest r){
  UserRecord u=requireUser(id);if(!passwords.matches(r.currentPassword(),u.passwordHash()))throw err("INVALID_CREDENTIALS",401);
  if(isAdministrativeRole(u.role()) && passwords.matches(r.newPassword(),u.passwordHash()))
   throw err("PASSWORD_REUSE_NOT_ALLOWED",400);
  if(!users.updatePasswordIfCurrent(id,u.passwordHash(),passwords.encode(r.newPassword())))throw err("INVALID_CREDENTIALS",401);
 }
 public void forgot(IdentityDtos.ForgotRequest r){
  users.byIdentifier(r.email()).filter(u->u.active()&&u.email()!=null).ifPresent(u->{try{mailer.send(u.email(),resets.issue(u));}catch(Exception ex){log.warn("Password reset email delivery failed");}});
 }
 @Transactional public void reset(String token,String newPassword){
  UUID id;
  try{
   String decoded=new String(java.util.Base64.getUrlDecoder().decode(token),java.nio.charset.StandardCharsets.UTF_8);
   id=UUID.fromString(decoded.split("\\.",3)[0]);
  }catch(Exception e){throw err("INVALID_TOKEN",401);}
  UserRecord u=users.byId(id).filter(UserRecord::active).orElseThrow(()->err("INVALID_TOKEN",401));
  if(!resets.verify(token,u))throw err("INVALID_TOKEN",401);
  if(isAdministrativeRole(u.role()) && passwords.matches(newPassword,u.passwordHash()))
   throw err("PASSWORD_REUSE_NOT_ALLOWED",400);
  if(!users.updatePasswordIfCurrent(id,u.passwordHash(),passwords.encode(newPassword)))throw err("INVALID_TOKEN",401);
 }
 private static boolean isAdministrativeRole(String role){return "ADMIN".equals(role)||"EDITOR".equals(role);}
 private static String blank(String s){return s==null||s.isBlank()?null:s;}
 private static BusinessException err(String code,int status){
  String ar=switch(code){case "EMAIL_OR_PHONE_REQUIRED"->"مطلوب بريد إلكتروني أو رقم هاتف";case "EMAIL_ALREADY_REGISTERED"->"البريد الإلكتروني مسجل مسبقًا";case "PHONE_ALREADY_REGISTERED"->"رقم الهاتف مسجل مسبقًا";case "INVALID_CREDENTIALS"->"البريد الإلكتروني أو كلمة المرور غير صحيحة";case "INVALID_TOKEN"->"رمز الدخول غير صالح أو منتهٍ";case "UNAUTHENTICATED"->"يجب تسجيل الدخول";case "FORBIDDEN"->"ليس لديك صلاحية لهذا الإجراء";case "PASSWORD_REUSE_NOT_ALLOWED"->"يجب اختيار كلمة مرور مختلفة عن الحالية";default->"بيانات الإدخال غير صحيحة";};
  String en=switch(code){case "EMAIL_OR_PHONE_REQUIRED"->"Email or phone is required";case "EMAIL_ALREADY_REGISTERED"->"Email is already registered";case "PHONE_ALREADY_REGISTERED"->"Phone is already registered";case "INVALID_CREDENTIALS"->"Invalid email or password";case "INVALID_TOKEN"->"Invalid or expired token";case "UNAUTHENTICATED"->"Authentication required";case "FORBIDDEN"->"Administrative access is not allowed";case "PASSWORD_REUSE_NOT_ALLOWED"->"The new password must differ from the current password";default->"Invalid input data";};
  return new BusinessException(code,ar,en,HttpStatus.valueOf(status),Map.of());
 }
}