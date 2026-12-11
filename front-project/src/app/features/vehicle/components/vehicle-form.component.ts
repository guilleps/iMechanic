import { Component, DestroyRef, inject, input, OnInit, output, signal } from '@angular/core';
import { rxResource, takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { Observable } from 'rxjs';
import { errorMessage } from '../../../core/http/api-error';
import { AppValidators } from '../../../shared/forms/app-validators';
import { applyServerErrors, blankToNull } from '../../../shared/forms/server-errors';
import { AlertComponent } from '../../../shared/ui/alert.component';
import { FormFieldComponent } from '../../../shared/ui/form-field.component';
import { VehicleCatalogApi } from '../data/vehicle-catalog.api';
import {
  Brand,
  Vehicle,
  VEHICLE_TYPE_LABELS,
  VEHICLE_TYPES,
  VehicleRequest,
  VehicleType,
} from '../data/vehicle.models';

/** Valor de los selects de marca y modelo para escribirlos a mano. */
const OTHER = 'other';

/**
 * Alta y edición de un vehículo. Standalone: lo usan el taller (ficha del cliente, ficha del
 * vehículo, nueva orden) y el cliente (mis vehículos); cada uno pasa la llamada al backend en save.
 */
@Component({
  selector: 'app-vehicle-form',
  imports: [ReactiveFormsModule, FormFieldComponent, AlertComponent],
  templateUrl: './vehicle-form.component.html',
})
export class VehicleFormComponent implements OnInit {
  private readonly catalog = inject(VehicleCatalogApi);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  readonly vehicle = input<Vehicle | null>(null);
  /** Placa sugerida al registrar (por ejemplo, la que se buscó al crear una orden). */
  readonly plate = input<string | null>(null);
  readonly save = input.required<(request: VehicleRequest) => Observable<Vehicle>>();
  readonly submitLabel = input('Guardar vehículo');
  readonly saved = output<Vehicle>();
  readonly cancelled = output<void>();

  protected readonly other = OTHER;
  protected readonly types = VEHICLE_TYPES;
  protected readonly typeLabels = VEHICLE_TYPE_LABELS;

  protected readonly form = this.fb.group({
    plate: ['', [Validators.required, AppValidators.plate]],
    brandId: ['', Validators.required],
    brandName: ['', Validators.maxLength(60)],
    modelId: [''],
    modelName: ['', Validators.maxLength(60)],
    year: [null as number | null, [Validators.min(1950), Validators.max(2100)]],
    color: ['', Validators.maxLength(30)],
    type: ['CAR' as VehicleType, Validators.required],
  });

  private readonly brandId = toSignal(this.form.controls.brandId.valueChanges, {
    initialValue: '',
  });
  private readonly modelId = toSignal(this.form.controls.modelId.valueChanges, {
    initialValue: '',
  });
  protected readonly brands = rxResource({ stream: () => this.catalog.brands() });
  protected readonly models = rxResource({
    params: () => this.catalogBrandId() ?? undefined,
    stream: ({ params: brandId }) => this.catalog.modelsOf(brandId),
  });
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.form.controls.brandId.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.updateRules());
    this.form.controls.modelId.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.updateRules());

    const vehicle = this.vehicle();
    if (vehicle) {
      this.form.patchValue({
        plate: vehicle.plate,
        year: vehicle.year,
        color: vehicle.color ?? '',
        type: vehicle.type,
      });
      this.catalog.brands().subscribe({
        next: (brands) => this.fillBrandAndModel(vehicle, brands),
        error: () => this.fillBrandAndModel(vehicle, []),
      });
    } else if (this.plate()) {
      this.form.controls.plate.setValue(this.plate()!.toUpperCase());
    }
  }

  /** Id de la marca elegida del catálogo, o null si es "otra" o aún no se elige. */
  protected catalogBrandId(): number | null {
    const value = this.brandId();
    return value && value !== OTHER ? Number(value) : null;
  }

  protected isOtherBrand(): boolean {
    return this.brandId() === OTHER;
  }

  protected isOtherModel(): boolean {
    return this.isOtherBrand() || this.modelId() === OTHER;
  }

  /** Al cambiar de marca, el modelo elegido deja de valer. */
  protected onBrandChange(): void {
    this.form.patchValue({ modelId: '', modelName: '' });
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.error.set(null);
    this.save()(this.buildRequest()).subscribe({
      next: (vehicle) => {
        this.saving.set(false);
        this.saved.emit(vehicle);
      },
      error: (error: unknown) => {
        this.saving.set(false);
        if (!applyServerErrors(this.form, error, { brand: 'brandName', model: 'modelName' })) {
          this.error.set(errorMessage(error));
        }
      },
    });
  }

  private buildRequest(): VehicleRequest {
    const value = this.form.getRawValue();
    const common = {
      plate: value.plate.trim().toUpperCase(),
      year: value.year === null || (value.year as unknown) === '' ? null : Number(value.year),
      color: blankToNull(value.color),
      type: value.type,
    };
    if (!this.isOtherModel()) {
      return { ...common, modelId: Number(value.modelId), brand: null, model: null };
    }
    const brands = this.brands.hasValue() ? this.brands.value() : [];
    const brand = this.isOtherBrand()
      ? value.brandName.trim()
      : (brands.find((item) => item.id === this.catalogBrandId())?.name ?? '');
    return { ...common, modelId: null, brand, model: value.modelName.trim() };
  }

  /** Marca del catálogo (si existe) y modelo del catálogo o escrito a mano. */
  private fillBrandAndModel(vehicle: Vehicle, brands: Brand[]): void {
    const brand = brands.find((item) => item.name.toLowerCase() === vehicle.brand.toLowerCase());
    if (!brand) {
      this.form.patchValue({
        brandId: OTHER,
        brandName: vehicle.brand,
        modelId: '',
        modelName: vehicle.model,
      });
    } else if (vehicle.modelId !== null) {
      this.form.patchValue({ brandId: String(brand.id), modelId: String(vehicle.modelId) });
    } else {
      this.form.patchValue({ brandId: String(brand.id), modelId: OTHER, modelName: vehicle.model });
    }
    this.form.markAsPristine();
  }

  /** Qué campos son obligatorios según se elija del catálogo o se escriba a mano. */
  private updateRules(): void {
    const { brandName, modelId, modelName } = this.form.controls;
    this.setRequired(brandName, this.isOtherBrand(), Validators.maxLength(60));
    this.setRequired(modelId, this.catalogBrandId() !== null);
    this.setRequired(modelName, this.isOtherModel(), Validators.maxLength(60));
  }

  private setRequired(
    control: AbstractControl,
    required: boolean,
    ...validators: ValidatorFn[]
  ): void {
    control.setValidators(required ? [AppValidators.requiredText, ...validators] : validators);
    control.updateValueAndValidity({ emitEvent: false });
  }
}
