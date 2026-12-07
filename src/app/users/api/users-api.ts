import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map } from 'rxjs';
import { ApiListResponse, ApiSingleResponse, User, UserPayload } from '../models/user.model';

@Injectable({ providedIn: 'root' })
export class UsersApi {
  private readonly httpClient = inject(HttpClient);
  private readonly usersUrl = '/v1/usuario';

  listUsers() {
    return this.httpClient.get<ApiListResponse<User>>(this.usersUrl).pipe(map((response) => response.data));
  }

  getUser(userId: number) {
    return this.httpClient.get<ApiSingleResponse<User>>(`${this.usersUrl}/${userId}`)
      .pipe(map((response) => response.data));
  }

  createUser(userData: UserPayload) {
    return this.httpClient.post<ApiSingleResponse<User>>(this.usersUrl, userData)
      .pipe(map((response) => response.data));
  }

  updateUser(userId: number, userData: UserPayload) {
    return this.httpClient.put<ApiSingleResponse<User>>(this.usersUrl, { ...userData, id: userId })
      .pipe(map((response) => response.data));
  }

  deleteUser(userId: number) {
    return this.httpClient.delete<void>(`${this.usersUrl}/${userId}`);
  }
}
