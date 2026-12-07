import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { catchError, finalize, map, of, switchMap } from 'rxjs';
import { UsersApi } from '../../api/users-api';
import { BRAZILIAN_STATES } from '../../constants/states';
import { UserPayload } from '../../models/user.model';

const PASSWORD_POLICY = Validators.pattern(/^(?=.*[A-Za-z])(?=.*\d)(?=.*[^A-Za-z\d]).{8,128}$/);

@Component({
  selector: 'app-user-form',
  imports: [ReactiveFormsModule],
  templateUrl: './user-form.component.html',
  styleUrl: './user-form.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class UserFormComponent implements OnInit {
  private readonly formBuilder = inject(FormBuilder).nonNullable;
  private readonly activatedRoute = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly usersApi = inject(UsersApi);
  private readonly destroyRef = inject(DestroyRef);
  private readonly currentUserId = signal<number | null>(null);
  private readonly userLoadFailed = signal(false);
  private readonly isSavingUser = signal(false);

  protected readonly isLoadingUser = signal(false);
  protected readonly errorMessage = signal('');
  protected readonly brazilianStates = BRAZILIAN_STATES;
  protected readonly maxBirthDate = new Date().toISOString().slice(0, 10);
  protected readonly isEditMode = computed(() => this.currentUserId() !== null);
  protected readonly pageTitle = computed(() => this.isEditMode() ? 'Editar usuário' : 'Novo usuário');
  protected readonly isSaveBlocked = computed(() =>
    this.isLoadingUser() || this.isSavingUser() || this.userLoadFailed()
  );

  protected readonly form = this.formBuilder.group({
    nome: ['', [Validators.required, Validators.minLength(3)]],
    dataNascimento: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    senha: ['', [Validators.required, PASSWORD_POLICY]],
    uf: ['', Validators.required],
    logradouro: ['', Validators.required],
    numero: ['', [Validators.required, Validators.pattern(/^[0-9]{1,32}$/)]]
  });

  ngOnInit(): void {
    this.observeUserRoute();
  }

  protected saveUser(): void {
    if (this.isSaveBlocked()) {
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { senha, ...registrationFields } = this.form.getRawValue();
    const userData: UserPayload = { ...registrationFields, senha: senha || undefined };
    const userId = this.currentUserId();
    const saveRequest = userId === null
      ? this.usersApi.createUser(userData)
      : this.usersApi.updateUser(userId, userData);

    this.isSavingUser.set(true);
    this.errorMessage.set('');
    saveRequest.pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.isSavingUser.set(false))
    ).subscribe({
      next: () => this.router.navigate(['/users']),
      error: (httpError: HttpErrorResponse) => this.errorMessage.set(httpError.status === 400
        ? httpError.error?.text ?? 'Revise os dados do formulário.'
        : 'Não foi possível salvar o usuário.')
    });
  }

  protected cancelEditing(): void {
    this.router.navigate(['/users']);
  }

  protected showFieldError(controlPath: string): boolean {
    const control = this.form.get(controlPath);
    return !!control && control.invalid && (control.dirty || control.touched);
  }

  private observeUserRoute(): void {
    this.activatedRoute.paramMap.pipe(
      map((routeParams) => {
        const routeId = routeParams.get('id');
        return routeId === null ? null : Number(routeId);
      }),
      switchMap((userId) => {
        this.prepareFormForRoute(userId);
        return userId === null ? of(null) : this.usersApi.getUser(userId).pipe(
          catchError((httpError: HttpErrorResponse) => {
            this.userLoadFailed.set(true);
            this.errorMessage.set(httpError.status === 404
              ? 'Usuário não encontrado.'
              : 'Não foi possível carregar o usuário.');
            return of(null);
          })
        );
      }),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe((user) => {
      if (user) {
        this.form.patchValue(user);
      }
      this.isLoadingUser.set(false);
    });
  }

  private prepareFormForRoute(userId: number | null): void {
    this.currentUserId.set(userId);
    this.isLoadingUser.set(this.isEditMode());
    this.userLoadFailed.set(false);
    this.errorMessage.set('');
    this.form.reset();

    const passwordControl = this.form.controls.senha;
    passwordControl.setValidators(this.isEditMode()
      ? PASSWORD_POLICY
      : [Validators.required, PASSWORD_POLICY]);
    passwordControl.updateValueAndValidity();
  }
}
