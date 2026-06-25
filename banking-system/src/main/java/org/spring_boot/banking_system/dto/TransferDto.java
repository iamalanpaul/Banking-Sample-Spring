package org.spring_boot.banking_system.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class TransferDto {
	private int senderId;
	private int receiverId;
	private double amount;
}
