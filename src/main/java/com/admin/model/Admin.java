package com.admin.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Entity
@Table(name="admin")
public class Admin implements UserDetails {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "admin_id")
	private Integer adminId;
	
	@Column(name = "create_time", nullable = false, updatable = false)
	@CreationTimestamp
	private Timestamp createTime;
	
	@Column(name = "admin_account", length = 20, nullable = false, unique = true)
	private String adminAccount;
	
	@Column(name = "admin_password", length = 225, nullable = false)
	private String adminPassword;
	
	@Column(name = "phone_number", length = 10, nullable = false)
	private String phoneNumber;
	
	@Column(name = "email", length = 100, nullable = false, unique = true)
	private String email;
	
	@Column(name = "status", nullable = false)
	private Byte status; 
	
	@Column(name = "permissions", nullable = false)
	private Byte permissions; 
	
	public Admin() {
		super();
	}

	public Admin(Integer adminId, Timestamp createTime, String adminAccount, String adminPassword, String phoneNumber,
			String email, Byte status, Byte permissions) {
		super();
		this.adminId = adminId;
		this.createTime = createTime;
		this.adminAccount = adminAccount;
		this.adminPassword = adminPassword;
		this.phoneNumber = phoneNumber;
		this.email = email;
		this.status = status;
		this.permissions = permissions;
	}

	// UserDetails 接口方法
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		List<GrantedAuthority> authorities = new ArrayList<>();
		if (permissions != null && permissions == 1) {
			authorities.add(new SimpleGrantedAuthority("ROLE_SUPERVISOR"));
		} else {
			authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
		}
		return authorities;
	}

	@Override
	public String getPassword() {
		return adminPassword;
	}

	@Override
	public String getUsername() {
		return email;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return status != null && status != 0;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return status != null && status == 1;
	}

	public Integer getAdminId() {
		return adminId;
	}

	public void setAdminId(Integer adminId) {
		this.adminId = adminId;
	}

	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public String getAdminAccount() {
		return adminAccount;
	}

	public void setAdminAccount(String adminAccount) {
		this.adminAccount = adminAccount;
	}

	public String getAdminPassword() {
		return adminPassword;
	}

	public void setAdminPassword(String adminPassword) {
		this.adminPassword = adminPassword;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Byte getStatus() {
		return status;
	}

	public void setStatus(Byte status) {
		this.status = status;
	}

	public Byte getPermissions() {
		return permissions;
	}

	public void setPermissions(Byte permissions) {
		this.permissions = permissions;
	}
}
