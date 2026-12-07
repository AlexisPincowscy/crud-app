import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { UsersApi } from './users-api';

describe('UsersApi', () => {
  let usersApi: UsersApi;
  let httpTesting: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    usersApi = TestBed.inject(UsersApi);
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('lists users through the API', () => {
    usersApi.listUsers().subscribe((users) => expect(users).toEqual([]));
    httpTesting.expectOne({ method: 'GET', url: '/v1/usuario' })
      .flush({ data: [], total: 0, message: { category: 'INFO', code: 'INF_000', text: 'OK' } });
  });

  it('deletes a user through the API', () => {
    usersApi.deleteUser(123).subscribe();
    httpTesting.expectOne({ method: 'DELETE', url: '/v1/usuario/123' })
      .flush({ message: { category: 'INFO', code: 'INF_004', text: 'OK' } });
  });

  it('sends the id in the body when updating a user', () => {
    const payload = {
      nome: 'Jane Doe', dataNascimento: '1990-05-10', email: 'jane@example.com',
      uf: 'SP', logradouro: 'Rua A', numero: '10'
    };
    usersApi.updateUser(7, payload).subscribe((user) => expect(user.id).toBe(7));
    const request = httpTesting.expectOne({ method: 'PUT', url: '/v1/usuario' });
    expect(request.request.body).toEqual({ ...payload, id: 7 });
    request.flush({ data: { ...payload, id: 7 }, message: { category: 'INFO', code: 'INF_003', text: 'OK' } });
  });
});
