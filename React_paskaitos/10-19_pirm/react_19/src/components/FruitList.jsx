const fruits = ['Apple', 'Banana', 'Cherry'];

function FruitList() {
    return (
        <ul>
            {fruits.map((fruit) => {
                return <li key={fruit}>{fruit}</li>;
            })}
        </ul>
    );
}

export default FruitList;