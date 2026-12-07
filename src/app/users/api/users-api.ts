import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { User, UserPayload } from '../models/user.model';

@Injectable({ providedIn: 'root' })
export class UsersApi {
  private readonly httpClient = inject(HttpClient);
  private readonly usersUrl = '/api/users';

  listUsers() {
    return this.httpClient.get<User[]>(this.usersUrl);
  }

  getUser(userId: string) {
    return this.httpClient.get<User>(`${this.usersUrl}/${userId}`);
  }

  createUser(userData: UserPayload) {
    return this.httpClient.post<User>(this.usersUrl, userData);
  }

  updateUser(userId: string, userData: UserPayload) {
    return this.httpClient.put<User>(`${this.usersUrl}/${userId}`, userData);
  }

  deleteUser(userId: string) {
    return this.httpClient.delete<void>(`${this.usersUrl}/${userId}`);
  }
}
