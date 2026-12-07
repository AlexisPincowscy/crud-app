import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { UsersApi } from '../../api/users-api';
import { User } from '../../models/user.model';

@Component({
  selector: 'app-users-list',
  imports: [RouterLink, DatePipe],
  templateUrl: './users-list.component.html',
  styleUrl: './users-list.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class UsersListComponent implements OnInit {
  private readonly usersApi = inject(UsersApi);
  private readonly destroyRef = inject(DestroyRef);
  private readonly loadedUsers = signal<User[]>([]);

  protected readonly isLoadingUsers = signal(true);
  protected readonly errorMessage = signal('');
  protected readonly userIdBeingDeleted = signal<string | null>(null);
  protected readonly nameSearch = signal('');
  protected readonly visibleUsers = computed(() => {
    const normalizedSearch = this.nameSearch().trim().toLowerCase();
    return this.loadedUsers().filter((user) => user.fullName.toLowerCase().includes(normalizedSearch));
  });

  ngOnInit(): void {
    this.loadUsers();
  }

  protected updateNameSearch(searchText: string): void {
    this.nameSearch.set(searchText);
  }

  protected deleteUser(user: User): void {
    if (!window.confirm(`Deseja remover ${user.fullName}?`)) {
      return;
    }

    this.errorMessage.set('');
    this.userIdBeingDeleted.set(user.id);
    this.usersApi.deleteUser(user.id).pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.userIdBeingDeleted.set(null))
    ).subscribe({
      next: () => this.loadedUsers.update((users) => users.filter(({ id }) => id !== user.id)),
      error: () => this.errorMessage.set('Não foi possível excluir o usuário.')
    });
  }

  private loadUsers(): void {
    this.usersApi.listUsers().pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.isLoadingUsers.set(false))
    ).subscribe({
      next: (users) => this.loadedUsers.set(users),
      error: () => this.errorMessage.set('Não foi possível carregar os usuários.')
    });
  }
}
