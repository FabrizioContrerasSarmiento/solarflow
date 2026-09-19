'use client';

import React, { useEffect, useState, useCallback } from 'react';
import { AppShell } from '../../../components/layout/AppShell';
import { PageHeader } from '../../../components/ui/PageHeader';
import { SearchInput } from '../../../components/ui/SearchInput';
import { Select } from '../../../components/ui/Select';
import { Button } from '../../../components/ui/Button';
import { Table } from '../../../components/ui/Table';
import { Badge } from '../../../components/ui/Badge';
import { Pagination } from '../../../components/ui/Pagination';
import { Modal } from '../../../components/ui/Modal';
import { Input } from '../../../components/ui/Input';
import { Loading } from '../../../components/ui/Loading';
import { ErrorState } from '../../../components/ui/ErrorState';
import { ConfirmDialog } from '../../../components/ui/ConfirmDialog';
import { inventoryService } from '../../../services/inventory';
import { projectService } from '../../../services/projects';
import { Product, Category, InventoryMovement, Project, PaginatedResponse } from '../../../types';
import { ArrowDownLeft, AlertTriangle, Plus, Tag, Trash2 } from 'lucide-react';

export default function InventoryPage() {
  const [activeTab, setActiveTab] = useState<'products' | 'movements'>('products');

  // Products State
  const [productsData, setProductsData] = useState<PaginatedResponse<Product> | null>(null);
  const [categories, setCategories] = useState<Category[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);
  const [search, setSearch] = useState('');
  const [selectedCategory, setSelectedCategory] = useState<string>('');
  const [lowStockOnly, setLowStockOnly] = useState(false);

  // Movements State
  const [movementsData, setMovementsData] = useState<PaginatedResponse<InventoryMovement> | null>(null);
  const [movementsPage, setMovementsPage] = useState(0);

  // Product Form Modal
  const [isProductModalOpen, setIsProductModalOpen] = useState(false);
  const [editingProduct, setEditingProduct] = useState<Product | null>(null);
  const [productForm, setProductForm] = useState({
    name: '',
    description: '',
    sku: '',
    price: '',
    stock: '',
    minimumStock: '',
    categoryId: '',
  });

  // Movement Register Modal
  const [isMovementModalOpen, setIsMovementModalOpen] = useState(false);
  const [movementType, setMovementType] = useState<'in' | 'out' | 'adjustment'>('in');
  const [movementForm, setMovementForm] = useState({
    productId: '',
    quantity: '',
    projectId: '',
    reason: '',
  });
  const [projects, setProjects] = useState<Project[]>([]);

  // Category Modal
  const [isCategoryModalOpen, setIsCategoryModalOpen] = useState(false);
  const [categoryName, setCategoryName] = useState('');

  const [formError, setFormError] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Delete Confirm
  const [deletingProduct, setDeletingProduct] = useState<Product | null>(null);
  const [isDeleting, setIsDeleting] = useState(false);

  const fetchProducts = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await inventoryService.getProducts(
        page,
        10,
        search,
        selectedCategory ? parseInt(selectedCategory) : undefined,
        lowStockOnly
      );
      setProductsData(res);
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setError((err as { message: string }).message);
      } else {
        setError('Error al cargar el inventario.');
      }
    } finally {
      setLoading(false);
    }
  }, [page, search, selectedCategory, lowStockOnly]);

  const fetchMovements = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await inventoryService.getMovements(movementsPage, 10);
      setMovementsData(res);
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setError((err as { message: string }).message);
      } else {
        setError('Error al cargar los movimientos de stock.');
      }
    } finally {
      setLoading(false);
    }
  }, [movementsPage]);

  useEffect(() => {
    inventoryService.getCategories().then((res) => setCategories(Array.isArray(res) ? res : (res as unknown as { content: Category[] })?.content || [])).catch(() => {});
    projectService.getProjects(0, 100).then((res) => setProjects(res.content)).catch(() => {});
  }, []);

  useEffect(() => {
    if (activeTab === 'products') {
      fetchProducts();
    } else {
      fetchMovements();
    }
  }, [activeTab, fetchProducts, fetchMovements]);

  const handleOpenProductCreate = () => {
    setEditingProduct(null);
    setProductForm({
      name: '',
      description: '',
      sku: '',
      price: '',
      stock: '0',
      minimumStock: '5',
      categoryId: categories.length > 0 ? categories[0].id.toString() : '',
    });
    setFormError('');
    setIsProductModalOpen(true);
  };

  const handleProductSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!productForm.name.trim() || !productForm.sku.trim()) {
      setFormError('Nombre y SKU son campos obligatorios.');
      return;
    }
    const parsedPrice = parseFloat(productForm.price);
    const parsedStock = parseInt(productForm.stock);
    const parsedMinStock = parseInt(productForm.minimumStock);

    if (isNaN(parsedPrice) || parsedPrice < 0) {
      setFormError('Ingrese un precio unitario válido mayor o igual a 0.');
      return;
    }
    if (isNaN(parsedStock) || parsedStock < 0) {
      setFormError('Ingrese un stock inicial válido mayor o igual a 0.');
      return;
    }
    if (isNaN(parsedMinStock) || parsedMinStock < 0) {
      setFormError('Ingrese un stock mínimo válido mayor o igual a 0.');
      return;
    }

    setFormError('');
    setIsSubmitting(true);
    try {
      const payload = {
        name: productForm.name.trim(),
        description: productForm.description ? productForm.description.trim() : undefined,
        sku: productForm.sku.trim(),
        price: parsedPrice,
        stock: parsedStock,
        minimumStock: parsedMinStock,
        categoryId: productForm.categoryId ? parseInt(productForm.categoryId) : undefined,
      };

      if (editingProduct) {
        await inventoryService.updateProduct(editingProduct.id, payload);
      } else {
        await inventoryService.createProduct(payload);
      }
      setIsProductModalOpen(false);
      fetchProducts();
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setFormError((err as { message: string }).message);
      } else {
        setFormError('Error al guardar el producto.');
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleMovementSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!movementForm.productId) {
      setFormError('Seleccione un producto.');
      return;
    }
    if (!movementForm.quantity || parseInt(movementForm.quantity) <= 0) {
      setFormError('Ingrese una cantidad mayor a cero.');
      return;
    }
    setFormError('');
    setIsSubmitting(true);
    try {
      await inventoryService.registerMovement(movementType, {
        productId: parseInt(movementForm.productId),
        quantity: parseInt(movementForm.quantity),
        projectId: movementForm.projectId ? parseInt(movementForm.projectId) : undefined,
        reason: movementForm.reason,
      });
      setIsMovementModalOpen(false);
      fetchProducts();
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setFormError((err as { message: string }).message);
      } else {
        setFormError('Error al registrar el movimiento de stock.');
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleCategorySubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!categoryName) return;
    setIsSubmitting(true);
    try {
      await inventoryService.createCategory({ name: categoryName });
      setIsCategoryModalOpen(false);
      const res = await inventoryService.getCategories();
      setCategories(Array.isArray(res) ? res : (res as unknown as { content: Category[] })?.content || []);
    } catch {
      alert('Error al crear categoría.');
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleDeleteProduct = async () => {
    if (!deletingProduct) return;
    setIsDeleting(true);
    try {
      await inventoryService.deleteProduct(deletingProduct.id);
      setDeletingProduct(null);
      fetchProducts();
    } catch {
      alert('Error al eliminar producto.');
    } finally {
      setIsDeleting(false);
    }
  };

  const productColumns = [
    {
      header: 'Producto',
      cell: (r: Product) => (
        <div>
          <div className="font-semibold text-slate-900">{r.name}</div>
          <div className="text-xs text-slate-400">SKU: {r.sku}</div>
        </div>
      ),
    },
    { header: 'Categoría', cell: (r: Product) => r.category ? r.category.name : '—' },
    { header: 'Precio Unitario', cell: (r: Product) => `$${r.price.toFixed(2)}` },
    {
      header: 'Stock Actual',
      cell: (r: Product) => (
        <span className={`font-bold ${r.stock <= r.minimumStock ? 'text-rose-600' : 'text-slate-900'}`}>
          {r.stock} unidades
        </span>
      ),
    },
    {
      header: 'Estado Stock',
      cell: (r: Product) => {
        if (r.stock === 0) return <Badge variant="danger">Sin Stock</Badge>;
        if (r.stock <= r.minimumStock) return <Badge variant="warning">Stock Bajo</Badge>;
        return <Badge variant="success">Normal</Badge>;
      },
    },
    {
      header: 'Acciones',
      cell: (r: Product) => (
        <div className="flex items-center gap-2">
          <button
            onClick={() => setDeletingProduct(r)}
            className="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-slate-100 rounded-lg transition-colors"
            title="Eliminar"
          >
            <Trash2 className="w-4 h-4" />
          </button>
        </div>
      ),
    },
  ];

  const movementColumns = [
    { header: 'ID', accessorKey: 'id' as keyof InventoryMovement, cell: (r: InventoryMovement) => `#${r.id}` },
    { header: 'Producto', cell: (r: InventoryMovement) => r.product ? r.product.name : '—' },
    {
      header: 'Tipo',
      cell: (r: InventoryMovement) => (
        <Badge variant={r.type === 'IN' ? 'success' : r.type === 'OUT' ? 'danger' : 'warning'}>
          {r.type}
        </Badge>
      ),
    },
    { header: 'Cantidad', accessorKey: 'quantity' as keyof InventoryMovement },
    { header: 'Stock Previo', accessorKey: 'previousStock' as keyof InventoryMovement },
    { header: 'Nuevo Stock', accessorKey: 'newStock' as keyof InventoryMovement },
    { header: 'Motivo', cell: (r: InventoryMovement) => r.reason || '—' },
    { header: 'Fecha', cell: (r: InventoryMovement) => new Date(r.movementDate).toLocaleDateString('es-AR') },
  ];

  return (
    <AppShell title="Inventario y Stock">
      <PageHeader
        title="Gestión de Inventario"
        description="Controla existencias de insumos solares, movimientos de almacén y alertas de stock."
        action={
          <div className="flex gap-2">
            <Button variant="outline" onClick={() => setIsCategoryModalOpen(true)}>
              <Tag className="w-4 h-4 mr-1.5" />
              Categoría
            </Button>
            <Button
              variant="secondary"
              onClick={() => {
                setMovementType('in');
                setMovementForm({ productId: productsData?.content[0]?.id.toString() || '', quantity: '1', projectId: '', reason: '' });
                setIsMovementModalOpen(true);
              }}
            >
              <ArrowDownLeft className="w-4 h-4 mr-1.5 text-emerald-600" />
              Movimiento Stock
            </Button>
            <Button onClick={handleOpenProductCreate}>
              <Plus className="w-4 h-4 mr-1.5" />
              Nuevo Producto
            </Button>
          </div>
        }
      />

      {/* Navigation Tabs */}
      <div className="flex border-b border-slate-200 mb-4">
        <button
          onClick={() => setActiveTab('products')}
          className={`px-4 py-2 text-sm font-semibold border-b-2 transition-colors ${
            activeTab === 'products'
              ? 'border-emerald-600 text-emerald-600'
              : 'border-transparent text-slate-500 hover:text-slate-700'
          }`}
        >
          Catálogo de Productos
        </button>
        <button
          onClick={() => setActiveTab('movements')}
          className={`px-4 py-2 text-sm font-semibold border-b-2 transition-colors ${
            activeTab === 'movements'
              ? 'border-emerald-600 text-emerald-600'
              : 'border-transparent text-slate-500 hover:text-slate-700'
          }`}
        >
          Historial de Movimientos
        </button>
      </div>

      {activeTab === 'products' && (
        <>
          <div className="flex flex-col sm:flex-row items-center justify-between gap-4 mb-4">
            <SearchInput
              value={search}
              onChange={(val) => {
                setSearch(val);
                setPage(0);
              }}
              placeholder="Buscar por producto o SKU..."
              className="w-full sm:max-w-md"
            />
            <div className="flex gap-2 w-full sm:w-auto">
              <Select
                value={selectedCategory}
                onChange={(e) => {
                  setSelectedCategory(e.target.value);
                  setPage(0);
                }}
                options={[
                  { value: '', label: 'Todas las Categorías' },
                  ...categories.map((c) => ({ value: c.id, label: c.name })),
                ]}
                className="w-full sm:w-48"
              />
              <Button
                variant={lowStockOnly ? 'primary' : 'outline'}
                size="sm"
                onClick={() => setLowStockOnly(!lowStockOnly)}
              >
                <AlertTriangle className="w-4 h-4 mr-1" />
                Stock Bajo
              </Button>
            </div>
          </div>

          {loading && <Loading message="Cargando productos..." />}
          {error && <ErrorState message={error} onRetry={fetchProducts} />}
          {!loading && !error && productsData && (
            <>
              <Table columns={productColumns} data={productsData.content} keyExtractor={(r) => r.id} />
              <Pagination
                currentPage={productsData.number}
                totalPages={productsData.totalPages}
                totalElements={productsData.totalElements}
                pageSize={productsData.size}
                onPageChange={(p) => setPage(p)}
              />
            </>
          )}
        </>
      )}

      {activeTab === 'movements' && (
        <>
          {loading && <Loading message="Cargando movimientos de stock..." />}
          {error && <ErrorState message={error} onRetry={fetchMovements} />}
          {!loading && !error && movementsData && (
            <>
              <Table columns={movementColumns} data={movementsData.content} keyExtractor={(r) => r.id} />
              <Pagination
                currentPage={movementsData.number}
                totalPages={movementsData.totalPages}
                totalElements={movementsData.totalElements}
                pageSize={movementsData.size}
                onPageChange={(p) => setMovementsPage(p)}
              />
            </>
          )}
        </>
      )}

      {/* New Product Modal */}
      <Modal
        isOpen={isProductModalOpen}
        onClose={() => setIsProductModalOpen(false)}
        title={editingProduct ? 'Editar Producto' : 'Nuevo Producto'}
        footer={
          <>
            <Button variant="outline" size="sm" onClick={() => setIsProductModalOpen(false)}>
              Cancelar
            </Button>
            <Button variant="primary" size="sm" onClick={handleProductSubmit} isLoading={isSubmitting}>
              Guardar Producto
            </Button>
          </>
        }
      >
        <form onSubmit={handleProductSubmit} className="space-y-4">
          {formError && <p className="text-xs text-rose-600 bg-rose-50 p-2.5 rounded-lg">{formError}</p>}
          <Input
            label="Nombre del Producto"
            required
            value={productForm.name}
            onChange={(e) => setProductForm({ ...productForm, name: e.target.value })}
            placeholder="Panel Solar 500W Monocristalino"
          />
          <Input
            label="SKU / Código Unico *"
            required
            value={productForm.sku}
            onChange={(e) => setProductForm({ ...productForm, sku: e.target.value })}
            placeholder="PAN-500W-001"
          />
          <Select
            label="Categoría"
            value={productForm.categoryId}
            onChange={(e) => setProductForm({ ...productForm, categoryId: e.target.value })}
            options={[
              { value: '', label: 'Sin categoría (Opcional)' },
              ...categories.map((c) => ({ value: c.id, label: c.name })),
            ]}
          />
          <div className="grid grid-cols-3 gap-3">
            <Input
              label="Precio Unitario"
              type="number"
              step="0.01"
              required
              value={productForm.price}
              onChange={(e) => setProductForm({ ...productForm, price: e.target.value })}
              placeholder="120.00"
            />
            <Input
              label="Stock Inicial"
              type="number"
              required
              value={productForm.stock}
              onChange={(e) => setProductForm({ ...productForm, stock: e.target.value })}
            />
            <Input
              label="Stock Mínimo"
              type="number"
              required
              value={productForm.minimumStock}
              onChange={(e) => setProductForm({ ...productForm, minimumStock: e.target.value })}
            />
          </div>
        </form>
      </Modal>

      {/* Movement Modal */}
      <Modal
        isOpen={isMovementModalOpen}
        onClose={() => setIsMovementModalOpen(false)}
        title="Registrar Movimiento de Stock"
        footer={
          <>
            <Button variant="outline" size="sm" onClick={() => setIsMovementModalOpen(false)}>
              Cancelar
            </Button>
            <Button variant="primary" size="sm" onClick={handleMovementSubmit} isLoading={isSubmitting}>
              Registrar Movimiento
            </Button>
          </>
        }
      >
        <form onSubmit={handleMovementSubmit} className="space-y-4">
          {formError && <p className="text-xs text-rose-600 bg-rose-50 p-2.5 rounded-lg">{formError}</p>}
          <Select
            label="Tipo de Movimiento"
            value={movementType}
            onChange={(e) => setMovementType(e.target.value as 'in' | 'out' | 'adjustment')}
            options={[
              { value: 'in', label: 'ENTRADA (Ingreso de material)' },
              { value: 'out', label: 'SALIDA (Uso en obra / despacho)' },
              { value: 'adjustment', label: 'AJUSTE (Corrección de inventario)' },
            ]}
          />
          <Select
            label="Producto *"
            value={movementForm.productId}
            onChange={(e) => setMovementForm({ ...movementForm, productId: e.target.value })}
            options={productsData?.content.map((p) => ({ value: p.id, label: `${p.name} (Stock: ${p.stock})` })) || []}
          />
          <Input
            label="Cantidad *"
            type="number"
            required
            value={movementForm.quantity}
            onChange={(e) => setMovementForm({ ...movementForm, quantity: e.target.value })}
          />
          {movementType === 'out' && (
            <Select
              label="Proyecto Destino (Opcional)"
              value={movementForm.projectId}
              onChange={(e) => setMovementForm({ ...movementForm, projectId: e.target.value })}
              options={[
                { value: '', label: 'Sin proyecto específico' },
                ...projects.map((p) => ({ value: p.id, label: p.name })),
              ]}
            />
          )}
          <Input
            label="Motivo / Observaciones"
            value={movementForm.reason}
            onChange={(e) => setMovementForm({ ...movementForm, reason: e.target.value })}
            placeholder="Ej. Recepción de proveedor / Remito #1234"
          />
        </form>
      </Modal>

      {/* Category Modal */}
      <Modal
        isOpen={isCategoryModalOpen}
        onClose={() => setIsCategoryModalOpen(false)}
        title="Crear Nueva Categoría"
        footer={
          <>
            <Button variant="outline" size="sm" onClick={() => setIsCategoryModalOpen(false)}>
              Cancelar
            </Button>
            <Button variant="primary" size="sm" onClick={handleCategorySubmit} isLoading={isSubmitting}>
              Crear Categoría
            </Button>
          </>
        }
      >
        <form onSubmit={handleCategorySubmit} className="space-y-4">
          <Input
            label="Nombre de Categoría"
            required
            value={categoryName}
            onChange={(e) => setCategoryName(e.target.value)}
            placeholder="Paneles Solares, Inversores, Baterías, etc."
          />
        </form>
      </Modal>

      {/* Delete Confirm */}
      <ConfirmDialog
        isOpen={!!deletingProduct}
        onClose={() => setDeletingProduct(null)}
        onConfirm={handleDeleteProduct}
        title="Eliminar Producto"
        message={`¿Estás seguro de eliminar "${deletingProduct?.name}" del catálogo?`}
        confirmText="Eliminar"
        isLoading={isDeleting}
      />
    </AppShell>
  );
}
