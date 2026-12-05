import Product from './Product'

function Products({ products }) {
  return (
    <div className="flex flex-row gap-4 p-4">
      {products.map((product) => (
        <Product key={product.id} product={product} />
      ))}
    </div>
  )
}

export default Products