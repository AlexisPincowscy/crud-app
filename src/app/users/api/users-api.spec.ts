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
    httpTesting.expectOne({ method: 'GET', url: '/api/users' }).flush([]);
  });

  it('deletes a user through the API', () => {
    usersApi.deleteUser('123').subscribe();
    httpTesting.expectOne({ method: 'DELETE', url: '/api/users/123' })
      .flush(null, { status: 204, statusText: 'No Content' });
  });
});
