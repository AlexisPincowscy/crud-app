export interface UserAddress {
  state: string;
  street: string;
  number: string;
}

export interface UserPayload {
  fullName: string;
  birthDate: string;
  email: string;
  password?: string;
  address: UserAddress;
}

export interface User {
  id: string;
  fullName: string;
  birthDate: string;
  email: string;
  address: UserAddress;
  createdAt: string;
  updatedAt: string;
}
