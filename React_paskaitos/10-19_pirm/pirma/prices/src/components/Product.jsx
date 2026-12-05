function Product({ product }) {
  const { title, price, onSale } = product

  return (
    <div className="border p-4 w-48 bg-gray-100">
      <h2 className="text-xl font-bold">{title}</h2>
      <p>${price}</p>
      {onSale && <p className="text-red-600 font-bold">SALE!</p>}
    </div>
  )
}

export default Product