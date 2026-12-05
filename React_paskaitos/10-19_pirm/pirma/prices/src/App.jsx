import Products from './components/Products'
import './App.css'

const products = [
  { id: 1, title: "Laptop", price: 999, onSale: true },
  { id: 2, title: "Headphones", price: 59, onSale: false },
  { id: 3, title: "Keyboard", price: 79, onSale: true },
]

function App() {
  return <Products products={products} />
}

export default App